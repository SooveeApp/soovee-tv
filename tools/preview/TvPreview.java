package online.soovee.tv;

import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.ZoneId;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** The app's own screens drawn on the Mac: no TV and no emulator needed. See README. */
public class TvPreview implements Paper {
    private static final float SPREAD = .00007f;
    private static Font font;
    private final Graphics2D g;
    private Shape before;

    private TvPreview(Graphics2D g) { this.g = g; }

    @Override public void box(float x, float y, float w, float h, float r, int fill, int edge, float t) {
        g.setPaint(new Color(fill, true));
        g.fill(new RoundRectangle2D.Float(x, y, w, h, 2 * r, 2 * r));
        if (t <= 0) return;
        g.setPaint(new Color(edge, true));
        g.setStroke(new BasicStroke(t));
        g.draw(new RoundRectangle2D.Float(x + t / 2, y + t / 2, w - t, h - t, 2 * r - t, 2 * r - t));
    }

    @Override public void shade(float x, float y, float w, float h, float r, int color) {
        g.setPaint(new GradientPaint(x, y, new Color(color, true), x + w, y + h, new Color(color & 0xFFFFFF | 0x99000000, true)));
        g.fill(new RoundRectangle2D.Float(x, y, w, h, 2 * r, 2 * r));
    }

    private void dark(float x, float y, float w, float h, boolean top) {
        float[] at = top ? new float[]{0, 1} : new float[]{0, .53f, 1};
        Color[] dark = top ? new Color[]{new Color(0xB005090D, true), new Color(0x0005090D, true)}
                : new Color[]{new Color(0x0005090D, true), new Color(0xD405090D, true), new Color(0xFA05090D, true)};
        g.setPaint(new LinearGradientPaint(x, y, x, y + h, at, dark));
        g.fill(new java.awt.geom.Rectangle2D.Float(x, y, w, h));
    }

    @Override public void scrim(float x, float y, float w, float h) { dark(x, y, w, h, false); }
    @Override public void topScrim(float x, float y, float w, float h) { dark(x, y, w, h, true); }

    private Font pen(float size, int weight) {
        return font.deriveFont(Map.of(TextAttribute.SIZE, size, TextAttribute.WEIGHT, weight >= 600 ? 2f : 1f));
    }

    @Override public void text(String s, float x, float base, float size, int weight, int color, float max) {
        if (max > 0 && width(s, size, weight) > max) {
            while (!s.isEmpty() && width(s + "…", size, weight) > max) s = s.substring(0, s.length() - 1);
            s += "…";
        }
        g.setPaint(new Color(color, true));
        // Java knows only the thinnest weight of the font: the others are the letters spread out and drawn thicker.
        g.setFont(pen(size, weight).deriveFont(Map.of(TextAttribute.TRACKING, SPREAD * (weight - 200))));
        Shape letters = new java.awt.font.TextLayout(s.isEmpty() ? " " : s, g.getFont(), g.getFontRenderContext())
                .getOutline(java.awt.geom.AffineTransform.getTranslateInstance(x, base));
        g.fill(letters);
        g.setStroke(new BasicStroke(size * (weight - 200) / 600f * .06f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(letters);
    }

    @Override public float width(String s, float size, int weight) {
        return (float) pen(size, weight).deriveFont(Map.of(TextAttribute.TRACKING, SPREAD * (weight - 200))).getStringBounds(s, g.getFontRenderContext()).getWidth();
    }

    private static final Map<String, String> SLUGS = new HashMap<>();

    private static BufferedImage read(String key) {
        String name = SLUGS.getOrDefault(key, key);
        try { return ImageIO.read(new File("app/src/main/assets/logos/" + name + ".png")); } catch (java.io.IOException none) { return null; }
    }

    @Override public float logo(String name) {
        BufferedImage logo = read(name);
        return logo == null ? 0 : logo.getWidth() / (float) logo.getHeight();
    }

    @Override public void picture(String name, float x, float y, float w, float h) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        BufferedImage logo = read(name);
        java.awt.geom.AffineTransform place = java.awt.geom.AffineTransform.getTranslateInstance(x, y);
        place.scale(w / logo.getWidth(), h / logo.getHeight());
        g.drawImage(logo, place, null);
    }

    @Override public void clip(float x, float y, float w, float h) { before = g.getClip(); g.clip(new java.awt.geom.Rectangle2D.Float(x, y, w, h)); }

    @Override public void unclip() { g.setClip(before); }

    private static void shot(NetworkStage stage, String file, boolean picture) throws Exception {
        BufferedImage image = new BufferedImage(1920, 1080, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.scale(2, 2);
        g.setPaint(picture ? new GradientPaint(0, 0, new Color(0x6FA3C9), 0, 540, new Color(0x2F4A3A))
                : new LinearGradientPaint(0, 0, 960, 540, new float[]{0, .5f, 1}, new Color[]{new Color(0x1B2A44), new Color(0x0D1626), new Color(0x1A1430)}));
        g.fillRect(0, 0, 960, 540);
        if (picture) scene(g, 0, 0, 960, 540);
        for (int i = 0; i < 60; i++) stage.move();
        float[] at = stage.window();
        if (at != null && stage.behind().kind() == Channel.Kind.TV) {
            scene(g, at[0], at[1], at[2], at[3]);
        }
        stage.draw(new TvPreview(g), NOW);
        ImageIO.write(image, "png", new File(file));
    }

    private static final String ABOUT = "Tady je celý popis, jak ho vysílá stanice: o čem pořad je, kdo v něm hraje a kdo ho natočil. Krátký se vejde rovnou sem. "
            + "Delší jde otevřít přes celý panel a číst po řádcích dál, zatímco obraz pořád hraje.";
    /** A landscape in place of the broadcast. */
    private static void scene(Graphics2D g, float x, float y, float w, float h) {
        java.awt.Shape clip = g.getClip();
        java.awt.geom.AffineTransform before = g.getTransform();
        g.clip(new java.awt.geom.Rectangle2D.Float(x, y, w, h));
        g.translate(x, y);
        g.scale(w / 960, h / 540);
        g.setPaint(new LinearGradientPaint(0, 0, 0, 380, new float[]{0, .6f, 1}, new Color[]{new Color(0x2B4C7E), new Color(0xD9826B), new Color(0xF6C98A)}));
        g.fillRect(0, 0, 960, 540);
        g.setColor(new Color(0xFFE9BF));
        g.fillOval(560, 215, 92, 92);
        int[][] ridges = {{0x7A5C7D, 300, 70, 210}, {0x4B4569, 350, 60, 150}, {0x2C3350, 405, 45, 110}, {0x161D33, 465, 30, 75}};
        for (int[] ridge : ridges) {
            java.awt.geom.Path2D hill = new java.awt.geom.Path2D.Double();
            hill.moveTo(0, 540);
            for (int at = 0; at <= 960; at += 6)
                hill.lineTo(at, ridge[1] - ridge[2] * Math.sin(at / (double) ridge[3] + ridge[1]) - ridge[2] * .4 * Math.sin(at / (ridge[3] * .37) + ridge[2]));
            hill.lineTo(960, 540);
            g.setColor(new Color(ridge[0]));
            g.fill(hill);
        }
        g.setTransform(before);
        g.setClip(clip);
    }

    private static final long NOW = 1798443660000L;   // 28 Dec 2026, 8:41 in Prague

    private static Channel channel(int id, String number, String name, boolean radio) {
        return new Channel(id, "tuner", number, name, "TYPE_DVB_T2", radio ? "SERVICE_TYPE_AUDIO" : "SERVICE_TYPE_AUDIO_VIDEO", true, true, 1, id, false);
    }

    public static void main(String[] args) throws Exception {
        font = Font.createFont(Font.TRUETYPE_FONT, new File("app/src/main/res/font/manrope.ttf"));
        String[] sent = {"CT 1 HD T2", "CT 2 HD T2", "CT 24 HD T2", "CT sport HD T2", "CT :D/art HD T2", "Nova Cinema", "NOVA", "Tv NOE",
                "TV Barrandov", "BARRANDOV KRIMI", "KINO BARRANDOV", "Seznam.cz TV", "A11", "SPEKTRUM HOME", "Warner TV", "JOJ Family", "Test-1",
                "Prima", "Prima COOL", "CNN Prima News", "Ocko STAR", "Retro Music TV"};
        String[] radio = {"CRo RADIOZURNAL T2", "CRo DVOJKA T2", "CRo RADIO WAVE T2", "Cesky Impuls", "Rock Zone 105,9"};
        List<Channel> all = new ArrayList<>();
        for (int i = 0; i < sent.length; i++) all.add(channel(i + 1, "" + (i + 1), sent[i], false));
        for (int i = 0; i < radio.length; i++) all.add(channel(i + 101, "" + (i + 39), radio[i], true));
        all = Names.tidy(all);
        for (Channel one : all) SLUGS.put(one.key(), Names.region(one.name()) != null ? "ct1" : Names.slug(one.name()));
        Map<String, List<Programme>> guides = new HashMap<>();
        String[][] shows = {{"Ranní zprávy", "Tajemství staré mapy", "Zprávy"}, {"Divoké řeky", "Koncert pod hvězdami", "Rozhovor"}, {"Zprávy", "Studio dnes", "Počasí"}, {"Lední hokej: finále", "Sportovní magazín", "Sestřihy"}, {"Kouzelný domek", "Pohádka o ztracené koruně", "Večerníček"}, {"Půlnoční vlak", "Poslední maják", "Filmové novinky"}, {"Kuchař na cestách", "Detektiv z přístavu", "Zprávy"}, {"Hudba v klášteře", "Poutní cesty", "Zamyšlení"}, {"Dům a zahrada", "Soudní síň", "Zprávy"}, {"Stopa v mlze", "Případ zmizelého obrazu", "Kriminální magazín"}, {"Kapitán a moře", "Léto na horách", "Zítřek začíná dnes"}, {"Výlety po hradech", "Retro kuchyně", "Cestopis"}, {"Hity dopoledne", "Klipy na přání", "Noční jízda"}, {"Proměny domů", "Opravdoví truhláři", "Dílna"}, {"Hvězdná hlídka", "Útěk z ostrova", "Rychlá kola"}, {"Rodinná sešlost", "Přátelé od vedle", "Veselé příhody"}, {"Doktorka z hor", "Vůně kávy", "Zprávy"}, {"Parta z garáže", "Vynálezci", "Smích na závěr"}, {"Zprávy naživo", "Ekonomika", "Svět dnes"}, {"Písničky pro radost", "Hudební žebříček", "Koncert"}, {"Zlaté desky", "Tanec v rytmu", "Vzpomínky"}, {"Odpolední magazín", "Zprávy", "Večerní host"}, {"Čtení na pokračování", "Rozhlasová hra", "Hudba"}, {"Nová hudba", "Host ve studiu", "Noční výběr"}, {"České písničky", "Na přání", "Večer s hudbou"}, {"Rockové odpoledne", "Kytary naplno", "Novinky"}};
        for (int i = 0; i < shows.length; i++) {
            long t = NOW - (17 + 9 * (i % 5)) * NetworkStage.MINUTE;
            List<Programme> guide = new ArrayList<>();
            for (int j = 0; j < shows[i].length; j++) {
                long end = t + (35 + (i * 13 + j * 22) % 50) * NetworkStage.MINUTE;
                guide.add(new Programme(shows[i][j], t, end, ABOUT, List.of("Skryté titulky")));
                t = end;
            }
            guides.put(all.get(i).key(), guide);
        }
        NetworkStage stage = new NetworkStage(Words.usual(), ZoneId.of("Europe/Prague"));
        stage.badge("Tuner televize", "", "");
        stage.guides(guides);
        stage.channels(all, null);
        stage.sort("původní");
        String to = args[0] + "/";
        Runnable none = () -> { };
        Menu.Mark no = Menu.Mark.NONE;
        shot(stage, to + "tv-kanaly.png", false);
        stage.play(all.get(2));
        stage.media("1920×1080 · 50 fps");
        stage.signal("MUX 21 · DVB-T2");
        stage.hbbtv("HbbTV", true);
        shot(stage, to + "tv-prehravac.png", true);
        stage.key(Keys.Key.OK, NOW);
        shot(stage, to + "tv-seznam.png", true);
        stage.key(Keys.Key.BACK, NOW);
        stage.key(Keys.Key.BACK, NOW);
        stage.key(Keys.Key.BACK, NOW);
        shot(stage, to + "tv-kanaly-obraz.png", false);
        stage.key(Keys.Key.LEFT, NOW);
        shot(stage, to + "tv-o-poradu.png", false);
        stage.key(Keys.Key.BACK, NOW);
        stage.key(Keys.Key.RIGHT, NOW);
        shot(stage, to + "tv-program.png", false);
        stage.stopped();
        stage.quiet();
        String a = "KANÁLY", b = "Z INTERNETU", c = "TELEVIZE";
        stage.settings(List.of(new Menu.Row(a, "Řazení", "Pořadí televize", no, none), new Menu.Row(a, "Regionální stanice", "ČT1 · Automaticky · ČT1 JZČ HD", no, none),
                new Menu.Row(a, "Loga stanic", "Z televize", no, none), new Menu.Row(a, "Obnovit seznam", "Po novém ladění televize", no, none),
                new Menu.Row(b, "IPTV playlisty", "Přidat playlist z internetu", no, none), new Menu.Row(b, "Program z internetu", "38 kanálů má program", no, none),
                new Menu.Row(b, "Vylepšení obrazu", "Vypnuto · jen pro IPTV", no, none),
                new Menu.Row(c, "Původní aplikace televize", "Ladění a nastavení tuneru", no, none)), "48 stanic z tuneru");
        stage.homeTab();
        shot(stage, to + "tv-nastaveni.png", false);
        stage.key(Keys.Key.BACK, NOW);
        List<Channel> tv = Channel.of(all, Channel.Kind.TV);
        stage.arrange(new Arranging("Srovnat kanály", NetworkStage.Rows.MAIN, tv, List.of(tv.get(0), tv.get(3))));
        for (int i = 0; i < 9; i++) stage.key(Keys.Key.RIGHT, NOW);
        stage.key(Keys.Key.HOLD, NOW);
        shot(stage, to + "tv-srovnat.png", false);
    }
}
