package com.pixelhero.world;

import com.pixelhero.core.GameConfig;
import com.pixelhero.core.Time;
import com.pixelhero.patterns.visitor.TouchVisitor;

public class Hero extends CircleEntity {
    public Hero(double x, double y, double r) { super(x,y,r); }

    public void move(double ax, double ay, double dt) {
        double len = Math.hypot(ax, ay);
        if (len > 0) {
            ax /= len; ay /= len;
            x += ax * GameConfig.get().HERO_SPEED * dt;
            y += ay * GameConfig.get().HERO_SPEED * dt;
        }
        x = Time.clamp(x, r, GameConfig.get().W - r);
        y = Time.clamp(y, r, GameConfig.get().H - r);
    }

    @Override public void accept(TouchVisitor v) { v.visit(this); }
}