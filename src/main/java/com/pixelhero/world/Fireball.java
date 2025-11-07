package com.pixelhero.world;

import com.pixelhero.patterns.visitor.TouchVisitor;

public class Fireball extends CircleEntity {
    private double vx, vy;

    private Fireball(double x, double y, double r, double vx, double vy) {
        super(x,y,r); this.vx=vx; this.vy=vy;
    }

    @Override public void accept(TouchVisitor v) {v.visit(this);}

    public static Fireball towards(double sx, double sy, double tx, double ty, double speed, double r){
        double dx = tx - sx, dy = ty - sy;
        double len = Math.hypot(dx, dy);
        double vx = (len==0?0:dx/len)*speed;
        double vy = (len==0?0:dy/len)*speed;
        return new Fireball(sx, sy, r, vx, vy);
    }

    // Create a rotated twin for small spread angles (+/- degrees)
    public Fireball withSpread(double deg){
        double rad = Math.toRadians(deg);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        double nvx = vx*cos - vy*sin;
        double nvy = vx*sin + vy*cos;
        return new Fireball(x, y, r, nvx, nvy);
    }

    public void update(double dt) { x += vx * dt; y += vy * dt; }
    public boolean outOf(double w, double h) { return x < -r || x > w + r || y < -r || y > h + r; }
}