package com.pixelhero.world;

import com.pixelhero.patterns.strategy.ShootingStrategy;
import com.pixelhero.patterns.visitor.TouchVisitor;

public class Boss extends Monster {
    public Boss(double x, double y, double r, ShootingStrategy s) {
        super(x,y,r,s);
    }

    @Override public void accept(TouchVisitor v) {v.visit(this);}
}

