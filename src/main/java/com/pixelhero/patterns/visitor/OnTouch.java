package com.pixelhero.patterns.visitor;

import com.pixelhero.events.EventBus;
import com.pixelhero.events.GameEvent;
import com.pixelhero.world.*;

public class OnTouch implements TouchVisitor {
    private final Hero hero;
    private final EventBus bus;
    private final int defeatedSoFar;
    private final boolean canSavePrincess;

    public OnTouch(Hero hero, EventBus bus, int defeatedSoFar, boolean canSavePrincess) {
        this.hero = hero;
        this.bus = bus;
        this.defeatedSoFar = defeatedSoFar;
        this.canSavePrincess = canSavePrincess;
    }

    @Override
    public void visit(Monster m) {
        if (hero.hits(m)) bus.publish(new GameEvent.MonsterDefeated(defeatedSoFar + 1));
    }

    @Override
    public void visit(Boss b) {
        if (hero.hits(b)) bus.publish(new GameEvent.BossDefeated());
    }

    @Override
    public void visit(Princess p) {
        if (canSavePrincess && hero.hits(p)) bus.publish(new GameEvent.PrincessSaved());
    }

    @Override
    public void visit(Fireball f) {
        if (hero.hits(f)) bus.publish(new GameEvent.HeroHit());
    }
}