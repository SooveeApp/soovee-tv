package online.soovee.tv;

/** What the screens are drawn on, in units of a 960 × 540 screen. The TV has one, the preview on the Mac another. */
interface Paper {
    void box(float x, float y, float w, float h, float round, int fill, int edge, float thick);

    /** A box fading from the colour to a thinner one, for channel tiles. */
    void shade(float x, float y, float w, float h, float round, int color);

    /** Darkness over the picture under a panel: growing downwards, or fading from the top. */
    void scrim(float x, float y, float w, float h, boolean top);

    /** Left-aligned on the baseline; cut with an ellipsis at max unless that is 0. */
    void text(String text, float x, float baseline, float size, int weight, int color, float max);

    /** The channel's logo from the app: how many times wider than tall, 0 when there is none. */
    float logo(String name);

    /** Draws that logo exactly there. */
    void picture(String name, float x, float y, float w, float h);

    float width(String text, float size, int weight);

    void clip(float x, float y, float w, float h);

    void unclip();
}
