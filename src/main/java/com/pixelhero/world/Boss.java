package com.pixelhero.world;

import com.pixelhero.patterns.strategy.ShootingStrategy;

public class Boss extends Monster {
    public Boss(double x, double y, double r, ShootingStrategy s) {
        super(x,y,r,s);
    }
}