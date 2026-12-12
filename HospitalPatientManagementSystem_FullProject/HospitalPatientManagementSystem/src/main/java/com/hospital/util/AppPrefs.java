package com.hospital.util;

import java.util.prefs.Preferences;

/** User preferences kept between runs. */
public final class AppPrefs {
    private static final Preferences PREFS = Preferences.userNodeForPackage(AppPrefs.class);

    private AppPrefs() { }

    public static boolean darkTheme() { return PREFS.getBoolean("darkTheme", false); }
    public static void setDarkTheme(boolean dark) { PREFS.putBoolean("darkTheme", dark); }

    public static String lastUser() { return PREFS.get("lastUser", ""); }
    public static void setLastUser(String username) { PREFS.put("lastUser", username); }
}
