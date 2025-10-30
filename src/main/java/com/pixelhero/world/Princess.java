package com.pixelhero.world;

public class Princess extends CircleEntity {
    private boolean locked = true; // locked at start

    public Princess(double x, double y, double r) { super(x, y, r); }

    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }
}