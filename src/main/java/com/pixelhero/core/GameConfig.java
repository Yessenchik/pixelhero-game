package com.pixelhero.core;

public final class GameConfig {
    private static final GameConfig INSTANCE = new GameConfig();

    public final double PRINCESS_MARGIN = 40;

    public final double W = 960, H = 540;

    public final double HERO_SPEED = 200;
    public final double HERO_RADIUS = 16;

    public final double MONSTER_RADIUS = 14;
    public final double BOSS_RADIUS = 28;

    public final double FIREBALL_RADIUS = 6;
    public final double FIREBALL_SPEED = 240;

    public final double BOSS_FIREBALL_RADIUS = 16; // bigger
    public final double BOSS_FIREBALL_SPEED  = 240;
    public final double BOSS_INITIAL_DELAY = 2.0; // seconds before first shot

    public final double MONSTER_COOLDOWN = 1.2;
    public final double BOSS_COOLDOWN    = 0.9;

    public final int MONSTERS_TOTAL = 5;

    private GameConfig() {}
    public static GameConfig get() { return INSTANCE; }
}