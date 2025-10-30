package com.pixelhero.core;

import com.pixelhero.events.EventBus;
import com.pixelhero.events.GameEvent;
import com.pixelhero.patterns.adapter.ArrowKeyAdapter;
import com.pixelhero.patterns.adapter.UnifiedKeyAdapter;
import com.pixelhero.patterns.adapter.WASDKeyAdapter;
import com.pixelhero.patterns.factory.EntityFactory;
import com.pixelhero.world.*;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Game {
    private final Canvas canvas;
    private final GraphicsContext g;
    private final GameConfig C = GameConfig.get();

    private GameState state = GameState.SPAWNING;

    private Hero hero;
    private Monster currentMonster;
    private Boss boss;
    private Princess princess;

    private final List<Fireball> fireballs = new ArrayList<>();
    private int defeated = 0;

    private InputHandler input;
    private final EventBus bus = new EventBus();

    private long lastNs = 0L;
    private AnimationTimer loop;

    public Game(Canvas canvas){
        this.canvas = canvas;
        this.g = canvas.getGraphicsContext2D();
        this.hero = EntityFactory.hero(C.W, C.H);
        this.input = new InputHandler(hero, new UnifiedKeyAdapter(new ArrowKeyAdapter(), new WASDKeyAdapter()));

        bus.subscribe(e -> {
            if (e instanceof GameEvent.MonsterDefeated m) {
                defeated = m.defeatedCount();
                if (defeated < C.MONSTERS_TOTAL) spawnNextMonster();
                else spawnBossAndPrincess();
            } else if (e instanceof GameEvent.HeroHit) {
                state = GameState.LOST;
            } else if (e instanceof GameEvent.BossDefeated) {
                state = GameState.RUNNING; // now save princess
            } else if (e instanceof GameEvent.PrincessSaved) {
                state = GameState.WON;
            }
        });

        spawnNextMonster();
        state = GameState.RUNNING;
    }

    public void attachInput(Scene scene){ input.attach(scene); }

    public void attachRestart(Scene scene){
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()){
                case R -> reset(scene);
                default -> { /* ignore */ }
            }
        });
    }

    public void start(){
        loop = new AnimationTimer() {
            @Override public void handle(long now) {
                if (lastNs == 0) lastNs = now;
                double dt = (now - lastNs) / 1_000_000_000.0;
                lastNs = now;
                update(dt);
                render();
            }
        };
        loop.start();
    }

    private void spawnNextMonster() { currentMonster = EntityFactory.monster(C.W, C.H); }
    private void spawnBossAndPrincess() {
        boss = EntityFactory.boss(C.W, C.H);
        princess = EntityFactory.princess(C.W, C.H);
        state = GameState.BOSS_FIGHT;
    }

    private void update(double dt){
        if (state==GameState.LOST || state==GameState.WON) return;

        input.update(dt);

        // Monsters shoot
        if (currentMonster != null) {
            currentMonster.shooting().tryShoot(currentMonster, hero.x(), hero.y(), dt)
                    .ifPresent(fireballs::add);
        }
        if (boss != null) {
            boss.shooting().tryShoot(boss, hero.x(), hero.y(), dt).ifPresent(f -> {
                // boss: add slight spread visually intimidating
                fireballs.add(f);
                fireballs.add(f.withSpread(-8));
            });
        }

        // Update fireballs
        Iterator<Fireball> it = fireballs.iterator();
        while (it.hasNext()){
            var fb = it.next();
            fb.update(dt);
            if (fb.outOf(C.W, C.H)) it.remove();
            else if (hero.hits(fb)) {
                bus.publish(new GameEvent.HeroHit());
                it.remove();
            }
        }

        // Hero vs monsters (touch = defeat)
        if (currentMonster != null && hero.hits(currentMonster)){
            currentMonster = null;
            bus.publish(new GameEvent.MonsterDefeated(defeated + 1));
        }

        // Boss defeat by touch
        if (boss != null && hero.hits(boss)) {
            boss = null;
            bus.publish(new GameEvent.BossDefeated());
        }

        // Save princess after boss
        if (princess != null && boss == null && hero.hits(princess)) {
            bus.publish(new GameEvent.PrincessSaved());
        }
    }

    private void render(){
        g.setFill(Color.web("#222"));
        g.fillRect(0,0,C.W,C.H);

        // HUD
        g.setFill(Color.WHITE);
        g.fillText("Defeated: " + defeated + "/" + C.MONSTERS_TOTAL, 12, 20);
        g.fillText("State: " + state, 12, 40);
        g.fillText("R: Restart", 12, 60);

        // Hero (blue)
        drawCircle(hero.x(), hero.y(), hero.r(), Color.DODGERBLUE);

        // Monster (red with reload bar)
        if (currentMonster != null){
            drawCircle(currentMonster.x(), currentMonster.y(), currentMonster.r(), Color.RED);
            double ratio = currentMonster.shooting().cooldownRatio();
            drawReloadBar(currentMonster.x(), currentMonster.y() - currentMonster.r() - 10, 40, 6, ratio);
        }

        // Boss (bigger red)
        if (boss != null){
            drawCircle(boss.x(), boss.y(), boss.r(), Color.CRIMSON);
            double ratio = boss.shooting().cooldownRatio();
            drawReloadBar(boss.x(), boss.y() - boss.r() - 12, 60, 8, ratio);
        }

        // Princess (pink)
        if (princess != null){
            drawCircle(princess.x(), princess.y(), princess.r(), Color.HOTPINK);
        }

        // Fireballs (orange)
        g.setFill(Color.ORANGE);
        for (var fb : fireballs) {
            g.fillOval(fb.x()-fb.r(), fb.y()-fb.r(), fb.r()*2, fb.r()*2);
        }

        if (state==GameState.LOST){
            centerMsg("YOU DIED! Press R to restart");
        } else if (state==GameState.WON){
            centerMsg("YOU SAVED THE PRINCESS! Press R to restart");
        }
    }

    private void drawCircle(double x, double y, double r, Color c){
        g.setFill(c);
        g.fillOval(x-r, y-r, r*2, r*2);
    }

    private void drawReloadBar(double cx, double cy, double w, double h, double ratio){
        double x = cx - w/2, y = cy - h/2;
        g.setFill(Color.GRAY);
        g.fillRoundRect(x, y, w, h, h, h);
        g.setFill(Color.LIME);
        g.fillRoundRect(x, y, w* Math.max(0, Math.min(1, ratio)), h, h, h);
        g.setStroke(Color.BLACK);
        g.strokeRoundRect(x, y, w, h, h, h);
    }

    private void centerMsg(String s){
        g.setFill(Color.WHITE);
        g.fillText(s, C.W/2 - 120, C.H/2);
    }

    private void reset(Scene scene){
        fireballs.clear();
        defeated = 0;
        state = GameState.SPAWNING;
        hero = EntityFactory.hero(C.W, C.H);
        input = new InputHandler(hero, new UnifiedKeyAdapter(new ArrowKeyAdapter(), new WASDKeyAdapter()));
        attachInput(scene);
        spawnNextMonster();
        princess = null;
        boss = null;
        state = GameState.RUNNING;
    }
}