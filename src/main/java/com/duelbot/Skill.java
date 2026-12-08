package com.duelbot;

import java.util.Locale;

/** Difficulty presets for a bot. */
public enum Skill {
    //     chase speed, extra ticks between swings, jump-crit chance, shield-raise chance per tick
    EASY(0.90, 10, 0.00f, 0.02f),
    NORMAL(1.10, 4, 0.35f, 0.06f),
    HARD(1.30, 0, 0.75f, 0.15f);

    public final double speed;
    public final int reaction;
    public final float critChance;
    public final float shieldChance;

    Skill(double speed, int reaction, float critChance, float shieldChance) {
        this.speed = speed;
        this.reaction = reaction;
        this.critChance = critChance;
        this.shieldChance = shieldChance;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Skill byName(String name) {
        for (Skill s : values()) {
            if (s.id().equalsIgnoreCase(name)) return s;
        }
        return null;
    }
}
