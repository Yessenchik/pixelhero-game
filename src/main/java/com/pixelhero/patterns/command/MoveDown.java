package com.pixelhero.patterns.command;

import com.pixelhero.world.Hero;

public class MoveDown implements Command {
    private final Hero hero;
    public MoveDown(Hero h) { this.hero = h; }
    @Override public void execute(double dt) { hero.move(0, 1, dt); }
}