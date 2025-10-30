package com.pixelhero.patterns.strategy;

import com.pixelhero.world.Fireball;
import com.pixelhero.world.Entity;

import java.util.Optional;

public interface ShootingStrategy {
    Optional<Fireball> tryShoot(Entity shooter, double targetX, double targetY, double dt);
    double cooldownRatio(); // 0..1 for rendering reload bar
}