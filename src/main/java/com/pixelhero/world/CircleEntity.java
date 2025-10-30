package com.pixelhero.world;

public abstract class CircleEntity implements Entity {
    protected double x, y, r;
    protected CircleEntity(double x, double y, double r){ this.x=x; this.y=y; this.r=r; }
    @Override public double x(){ return x; }
    @Override public double y(){ return y; }
    @Override public double r(){ return r; }
    @Override public void setPos(double nx, double ny){ x=nx; y=ny; }
}