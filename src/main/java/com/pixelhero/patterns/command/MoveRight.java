package com.pixelhero.patterns.command;

import com.pixelhero.world.Hero;

public class MoveRight implements Command {
    private final Hero hero;
    public MoveRight(Hero h) { this.hero = h; }
    @Override public void execute(double dt) { hero.move(1, 0, dt); }
}