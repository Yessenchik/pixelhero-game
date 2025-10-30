package com.pixelhero.world;

import com.pixelhero.patterns.strategy.ShootingStrategy;

public class Monster extends CircleEntity {
    private final ShootingStrategy shooting;
    public Monster(double x, double y, double r, ShootingStrategy shooting) {
        super(x,y,r);
        this.shooting = shooting;
    }
    public ShootingStrategy shooting(){ return shooting; }
}