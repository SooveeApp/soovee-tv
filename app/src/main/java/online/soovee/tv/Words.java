package online.soovee.tv;

/** The texts the screens need, so they can be drawn without Android. */
record Words(String channels, String guide, String radios, String favourites, String allChannels, String next,
             String noProgramme, String running, String tracks, String loading, String sideAll, String sideFavourites, Panels panels) {
    /** Over the picture. */
    record Panels(String onAir, String following, String count, String minutes, String picture, String backKey, String zapping, String listKeys) { }
}
