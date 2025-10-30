package com.pixelhero.patterns.strategy;

import com.pixelhero.core.GameConfig;
import com.pixelhero.world.Fireball;
import com.pixelhero.world.Entity;

import java.util.Optional;

public class MonsterShooting implements ShootingStrategy {
    private double cd;
    private final double initialDelay;

    public MonsterShooting() {
        this(2.0); // 2 seconds delay after spawn
    }
    public MonsterShooting(double initialDelaySeconds) {
        this.initialDelay = Math.max(0.0, initialDelaySeconds);
        this.cd = this.initialDelay;
    }

    @Override
    public Optional<Fireball> tryShoot(Entity shooter, double tx, double ty, double dt) {
        cd -= dt;
        if (cd <= 0) {
            cd = GameConfig.get().MONSTER_COOLDOWN;
            return Optional.of(Fireball.towards(
                    shooter.x(), shooter.y(),
                    tx, ty,
                    GameConfig.get().FIREBALL_SPEED,
                    GameConfig.get().FIREBALL_RADIUS
            ));
        }
        return Optional.empty();
    }

    @Override
    public double cooldownRatio() {
        // If still in initial delay, show progress toward first shot;
        // afterward, show regular cooldown progress.
        double c = (cd > GameConfig.get().MONSTER_COOLDOWN) ? initialDelay : GameConfig.get().MONSTER_COOLDOWN;
        double remaining = Math.max(0, cd);
        return 1.0 - Math.min(1.0, remaining / c);
    }
}