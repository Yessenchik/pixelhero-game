package com.pixelhero.patterns.command;

import com.pixelhero.world.Hero;

public class MoveUp implements Command {
    private final Hero hero;
    public MoveUp(Hero h) { this.hero = h; }
    @Override public void execute(double dt) { hero.move(0, -1, dt); }
}