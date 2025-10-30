package com.pixelhero.patterns.factory;

import com.pixelhero.core.GameConfig;
import com.pixelhero.patterns.strategy.BossShooting;
import com.pixelhero.patterns.strategy.MonsterShooting;
import com.pixelhero.util.RandomPosition;
import com.pixelhero.world.*;

public class EntityFactory {
    public static Hero hero(double w, double h) {
        return new Hero(w/2, h/2, GameConfig.get().HERO_RADIUS);
    }
    public static Monster monster(double w, double h) {
        var p = RandomPosition.any(w, h, 40);
        return new Monster(p[0], p[1], GameConfig.get().MONSTER_RADIUS, new MonsterShooting());
    }
    public static Boss boss(double w, double h) {
        var p = RandomPosition.any(w, h, 60);
        return new Boss(p[0], p[1], GameConfig.get().BOSS_RADIUS, new BossShooting());
    }
    public static Princess princess(double w, double h) {
        double r = 14;
        double m = GameConfig.get().PRINCESS_MARGIN;
        // fixed top-right corner (inside the bounds)
        double x = w - m;
        double y = m;
        return new Princess(x, y, r);
    }
}