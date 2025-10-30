package com.pixelhero.world;

public interface Entity {
    double x();
    double y();
    double r();

    void setPos(double nx, double ny);

    default boolean hits(Entity other) {
        double dx = x() - other.x();
        double dy = y() - other.y();
        double rr = r() + other.r();
        return dx*dx + dy*dy <= rr*rr;
    }
}