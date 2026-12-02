package me.RafaelAulerDeMeloAraujo.ScoreboardManager;

public final class LevelMath {
    private LevelMath() {}
    public static int level(int xp, int requirement) {
        return Math.max(0,xp) / Math.max(1,requirement);
    }
    public static int remaining(int xp, int requirement) {
        int step = Math.max(1,requirement);
        return step - Math.max(0,xp) % step;
    }
    public static int add(int xp, int delta) {
        return (int)Math.max(0,Math.min(Integer.MAX_VALUE,(long)Math.max(0,xp)+delta));
    }
}
