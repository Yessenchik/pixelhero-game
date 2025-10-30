package com.pixelhero.patterns.strategy;

import com.pixelhero.core.GameConfig;
import com.pixelhero.world.Fireball;
import com.pixelhero.world.Entity;

import java.util.Optional;

public class BossShooting implements ShootingStrategy {
    private double cd = 0;

    @Override
    public Optional<Fireball> tryShoot(Entity shooter, double tx, double ty, double dt) {
        cd -= dt;
        if (cd <= 0) {
            cd = GameConfig.get().BOSS_COOLDOWN;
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
        double c = GameConfig.get().BOSS_COOLDOWN;
        return 1.0 - Math.max(0, cd) / c;
    }
}