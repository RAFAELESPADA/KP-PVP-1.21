package me.RafaelAulerDeMeloAraujo.Listeners;

import java.util.regex.Pattern;

/** Parser for the historical KP-PVP BUILD-N version format. */
public final class BuildVersion {
    private static final Pattern FORMAT = Pattern.compile("(?:BUILD-)?([0-9]+)", Pattern.CASE_INSENSITIVE);
    private BuildVersion() {}

    public static int parse(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Missing build version");
        }
        var matcher = FORMAT.matcher(value.strip());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid build version");
        }
        return Integer.parseInt(matcher.group(1));
    }
}
