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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;

import com.pixelhero.patterns.visitor.OnTouch;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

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

    private static final double LOCK_PAD = 28;
    private static final double LOCK_ARC = 18;
    private static final double LOCK_THICK = 6;

    private boolean hotkeysInstalled = false;

    private boolean introVisible = true;
    private boolean introShown = false;     // show intro only once
    private double btnX, btnY, btnW = 200, btnH = 48;

    private static final double BUBBLE_TIME = 2.2;
    private static final double HELP_COOLDOWN = 0.7;
    private final List<Bubble> bubbles = new ArrayList<>();
    private double tSinceHelp = 0.0;
    private double tSinceRandom = 0.0;

    private static final String[] HERO_RANDOM = {
            "Stay calm", "On my way", "Keep moving!", "No fear."
    };
    private static final String[] PRINCESS_RANDOM = {
            "I'm here!", "Be careful!", "Watch out!"
    };
    private static final String[] BOSS_RANDOM = {};

    public Game(Canvas canvas){
        this.canvas = canvas;
        this.g = canvas.getGraphicsContext2D();

        this.hero = EntityFactory.hero(C.W, C.H);
        this.princess = EntityFactory.princess(C.W, C.H);
        this.princess.setLocked(true);

        this.input = new InputHandler(hero, new UnifiedKeyAdapter(new ArrowKeyAdapter(), new WASDKeyAdapter()));

        bus.subscribe(e -> {
            if (e instanceof GameEvent.MonsterDefeated m) {
                currentMonster = null;                  // <- important: remove defeated one
                defeated = m.defeatedCount();
                if (defeated < C.MONSTERS_TOTAL) {
                    spawnNextMonster();                 // spawn monster #2..#5
                } else {
                    spawnBossOnly();                    // after 5th, spawn boss
                }
            } else if (e instanceof GameEvent.HeroHit) {
                state = GameState.LOST;
            } else if (e instanceof GameEvent.BossDefeated) {
                boss = null;
                if (princess != null) princess.setLocked(false);
                sayPrincess("i am free!");
                state = GameState.RUNNING;
            } else if (e instanceof GameEvent.PrincessSaved) {
                state = GameState.WON;
            }
        });

        spawnNextMonster();
        state = GameState.RUNNING;
        layoutStartButton();
    }

    public void attachInput(Scene scene){
        input.attach(scene);

        if (!hotkeysInstalled) {
            scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                if (e.getCode() == KeyCode.R) {
                    e.consume();
                    reset(scene);
                } else if (introVisible && e.getCode() == KeyCode.ENTER) {
                    e.consume();
                    startGame();
                }
            });

            scene.setOnMouseClicked(e -> {
                if (!introVisible) return;
                if (e.getX() >= btnX && e.getX() <= btnX+btnW && e.getY() >= btnY && e.getY() <= btnY+btnH) {
                    startGame();
                }
            });

            hotkeysInstalled = true;
        }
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

    private void layoutStartButton() {
        btnX = C.W/2.0 - btnW/2.0;
        btnY = C.H/2.0 + 80;
    }

    private void startGame() {
        introVisible = false;
        introShown = true;
        sayHero("let's start");
        sayPrincess("save my life plz!");
    }

    private void spawnNextMonster() { currentMonster = EntityFactory.monster(C.W, C.H); }

    private void spawnBossOnly() {
        boss = EntityFactory.boss(C.W, C.H);
        sayBoss("I beat you!");
        state = GameState.BOSS_FIGHT;
    }

    private void update(double dt){
        if (state==GameState.LOST || state==GameState.WON) return;

        if (introVisible) {
            updateBubbles(dt);
            return;
        }

        double prevX = hero.x(), prevY = hero.y();
        input.update(dt);
        if (insideLockedCell(hero.x(), hero.y())) {
            hero.setPos(prevX, prevY);
            tSinceHelp += dt;
            if (tSinceHelp >= HELP_COOLDOWN) {
                sayPrincess("help!");
                tSinceHelp = 0.0;
            }
        } else {
            tSinceHelp = Math.min(tSinceHelp + dt, HELP_COOLDOWN);
        }

        if (currentMonster != null) {
            currentMonster.shooting().tryShoot(currentMonster, hero.x(), hero.y(), dt)
                    .ifPresent(fireballs::add);
        }
        if (boss != null) {
            boss.shooting().tryShoot(boss, hero.x(), hero.y(), dt)
                    .ifPresent(fireballs::add);
        }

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

        var touch = new OnTouch(
                hero,
                bus,
                defeated,
                princess != null && !princess.isLocked()
        );

        if (currentMonster != null) currentMonster.accept(touch);
        if (boss != null)            boss.accept(touch);
        if (princess != null)        princess.accept(touch);

        for (var fb : fireballs) fb.accept(touch);

        tSinceRandom += dt;
        if (tSinceRandom > 7.0) {
            maybeRandomQuip();
            tSinceRandom = 0.0;
        }

        updateBubbles(dt);
    }

    private void updateBubbles(double dt){
        Iterator<Bubble> it = bubbles.iterator();
        while (it.hasNext()){
            Bubble b = it.next();
            b.addTime(dt);
            if (b.time() >= b.duration()) it.remove();
        }
    }

    private void maybeRandomQuip() {
        int who = ThreadLocalRandom.current().nextInt(3);
        switch (who) {
            case 0 -> sayHero(HERO_RANDOM[ThreadLocalRandom.current().nextInt(HERO_RANDOM.length)]);
            case 1 -> sayPrincess(PRINCESS_RANDOM[ThreadLocalRandom.current().nextInt(PRINCESS_RANDOM.length)]);
            case 2 -> { if (boss != null) sayBoss(BOSS_RANDOM[ThreadLocalRandom.current().nextInt(BOSS_RANDOM.length)]); }
        }
    }

    private boolean insideLockedCell(double hx, double hy) {
        if (princess == null || !princess.isLocked()) return false;
        double halfW = princess.r() + LOCK_PAD;
        double halfH = princess.r() + LOCK_PAD;
        return Math.abs(hx - princess.x()) <= halfW && Math.abs(hy - princess.y()) <= halfH;
    }

    private void render(){
        g.setFill(Color.web("#222"));
        g.fillRect(0,0,C.W,C.H);

        g.setFill(Color.WHITE);
        g.fillText("Defeated: " + defeated + "/" + C.MONSTERS_TOTAL, 12, 20);
        g.fillText("State: " + state, 12, 40);
        g.fillText("R: Restart", 12, 60);

        drawCircle(hero.x(), hero.y(), hero.r(), Color.DODGERBLUE);

        if (currentMonster != null){
            drawCircle(currentMonster.x(), currentMonster.y(), currentMonster.r(), Color.RED);
            double ratio = currentMonster.shooting().cooldownRatio();
            drawReloadBar(currentMonster.x(), currentMonster.y() - currentMonster.r() - 10, 40, 6, ratio);
        }

        if (boss != null){
            drawCircle(boss.x(), boss.y(), boss.r(), Color.CRIMSON);
            double ratio = boss.shooting().cooldownRatio();
            drawReloadBar(boss.x(), boss.y() - boss.r() - 12, 60, 8, ratio);
        }

        if (princess != null){
            drawCircle(princess.x(), princess.y(), princess.r(), Color.HOTPINK);
            if (princess.isLocked()) {
                drawDashedRoundedRect(princess.x(), princess.y(), princess.r() + LOCK_PAD, princess.r() + LOCK_PAD, LOCK_ARC, LOCK_THICK);
            }
        }

        g.setFill(Color.ORANGE);
        for (var fb : fireballs) g.fillOval(fb.x()-fb.r(), fb.y()-fb.r(), fb.r()*2, fb.r()*2);

        drawBubbles();

        if (introVisible) drawIntro();

        if (state==GameState.LOST) centerMsg("YOU DIED! Press R to restart");
        else if (state==GameState.WON) centerMsg("YOU SAVED THE PRINCESS! Press R to restart");
    }

    private void drawBubbles(){
        for (var b : bubbles){
            var anchor = b.anchor();
            double ax = anchor.x(), ay = anchor.y();

            int dir = (anchor == princess) ? +1 : -1;      // princess: below; others: above
            double baseOffset = anchor.r() + 28;

            String text = b.text();
            double w = text.length() * 7 + 18;
            double h = 24;

            double px = ax + b.offX();
            double py = ay + dir * baseOffset + b.offY();

            // keep fully on-screen
            px = Math.max(8, Math.min(px, C.W - w - 8));
            py = Math.max(8, Math.min(py, C.H - h - 8));

            g.setFill(Color.rgb(0,0,0,0.55));
            g.fillRoundRect(px, py, w, h, 10, 10);
            g.setStroke(Color.WHITE);
            g.strokeRoundRect(px, py, w, h, 10, 10);
            g.setFill(Color.WHITE);
            g.fillText(text, px + 9, py + 16);
        }
    }

    private void drawIntro(){
        double w = C.W * 0.72, h = C.H * 0.62;
        double x = (C.W - w)/2.0, y = (C.H - h)/2.0 - 20;

        g.setFill(Color.rgb(0,0,0,0.7));
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setStroke(Color.WHITE);
        g.strokeRoundRect(x, y, w, h, 18, 18);

        double tx = x + 28, ty = y + 36;
        g.setFill(Color.WHITE);
        g.fillText("How to Play", tx, ty); ty += 26;
        g.fillText("Goal: Defeat 5 monsters, then the Boss. Reach the Princess to win.", tx, ty); ty += 22;
        g.fillText("Controls: Move with Arrow keys or WASD. Press R to restart.", tx, ty); ty += 22;
        g.fillText("The Princess is locked behind a dashed barrier. Defeat the Boss to unlock.", tx, ty); ty += 32;

        g.fillText("Tips:", tx, ty); ty += 20;
        g.fillText("• Touch monsters/boss to defeat them.", tx, ty); ty += 18;
        g.fillText("• Avoid fireballs. One hit and you lose.", tx, ty); ty += 18;

        double bx = btnX, by = btnY;
        g.setFill(Color.DARKSLATEGRAY);
        g.fillRoundRect(bx, by, btnW, btnH, 10, 10);
        g.setStroke(Color.WHITE);
        g.strokeRoundRect(bx, by, btnW, btnH, 10, 10);
        g.setFill(Color.WHITE);
        g.fillText("Start (Enter)", bx + 54, by + 30);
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
        g.fillRoundRect(x, y, w * Math.max(0, Math.min(1, ratio)), h, h, h);
        g.setStroke(Color.BLACK);
        g.strokeRoundRect(x, y, w, h, h, h);
    }

    private void drawDashedRoundedRect(double cx, double cy, double halfW, double halfH, double arc, double thickness) {
        g.setStroke(Color.GRAY);
        g.setLineWidth(thickness);
        g.setLineDashes(14, 10);
        double x = cx - halfW, y = cy - halfH;
        g.strokeRoundRect(x, y, halfW * 2, halfH * 2, arc, arc);
        g.setLineDashes(null);
        g.setLineWidth(1);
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
        input.attach(scene);                   // rebind movement ONLY

        currentMonster = null;
        boss = null;

        princess = EntityFactory.princess(C.W, C.H);
        princess.setLocked(true);

        // intro shows only once: keep it hidden after the first start
        introVisible = introShown ? false : true;
        if (introVisible) layoutStartButton();

        bubbles.clear();

        spawnNextMonster();
        state = GameState.RUNNING;

        scene.getRoot().requestFocus();
    }

    private static final class Bubble {
        private final Entity anchor;
        private final String text;
        private final double offX, offY, duration;
        private double time;

        Bubble(Entity anchor, String text, double offX, double offY, double duration, double time) {
            this.anchor = anchor; this.text = text; this.offX = offX; this.offY = offY; this.duration = duration; this.time = time;
        }
        Entity anchor(){ return anchor; }
        String text(){ return text; }
        double offX(){ return offX; }
        double offY(){ return offY; }
        double duration(){ return duration; }
        double time(){ return time; }
        void addTime(double dt){ this.time += dt; }
    }

    private void sayHero(String text){ bubbles.add(new Bubble(hero, text, 0, 0, BUBBLE_TIME, 0)); }
    private void sayPrincess(String text){ bubbles.add(new Bubble(princess, text, 0, 0, BUBBLE_TIME, 0)); }
    private void sayBoss(String text){ if (boss!=null) bubbles.add(new Bubble(boss, text, 0, 0, BUBBLE_TIME, 0)); }
}