package com.pixelhero.patterns.strategy;

import com.pixelhero.core.GameConfig;
import com.pixelhero.world.Entity;
import com.pixelhero.world.Fireball;

import java.util.Optional;

public class BossShooting implements ShootingStrategy {
    private double cd; // counts down to next shot
    private final double initialDelay;
    private boolean firstShotPending = true;

    public BossShooting() {
        this.initialDelay = GameConfig.get().BOSS_INITIAL_DELAY;
        this.cd = initialDelay; // wait before first shot
    }

    @Override
    public Optional<Fireball> tryShoot(Entity shooter, double tx, double ty, double dt) {
        cd -= dt;
        if (cd <= 0) {
            // after first shot, use normal boss cooldown cadence
            cd = GameConfig.get().BOSS_COOLDOWN;
            firstShotPending = false;

            return Optional.of(Fireball.towards(
                    shooter.x(), shooter.y(),
                    tx, ty,
                    GameConfig.get().BOSS_FIREBALL_SPEED,
                    GameConfig.get().BOSS_FIREBALL_RADIUS
            ));
        }
        return Optional.empty();
    }

    @Override
    public double cooldownRatio() {
        // While waiting for first shot, show progress vs initialDelay;
        // afterwards, show progress vs normal cooldown.
        double total = firstShotPending ? Math.max(0.0001, initialDelay)
                : GameConfig.get().BOSS_COOLDOWN;
        double remaining = Math.max(0, cd);
        double done = 1.0 - Math.min(1.0, remaining / total);
        return done;
    }
}