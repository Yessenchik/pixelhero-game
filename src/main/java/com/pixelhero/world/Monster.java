package com.pixelhero.world;

import com.pixelhero.patterns.strategy.ShootingStrategy;
import com.pixelhero.patterns.visitor.TouchVisitor;

public class Monster extends CircleEntity {
    private final ShootingStrategy shooting;
    public Monster(double x, double y, double r, ShootingStrategy shooting) {
        super(x,y,r);
        this.shooting = shooting;
    }
    public ShootingStrategy shooting(){ return shooting; }

    @Override public void accept(TouchVisitor v) {v.visit(this);}
}