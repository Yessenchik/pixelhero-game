package com.pixelhero.core;

import com.pixelhero.patterns.adapter.GameKey;
import com.pixelhero.patterns.adapter.KeyAdapter;
import com.pixelhero.patterns.command.*;
import com.pixelhero.world.Hero;
import javafx.scene.Scene;

import java.util.HashSet;
import java.util.Set;

public class InputHandler {
    private final Set<String> keys = new HashSet<>();
    private final MoveUp up; private final MoveDown down; private final MoveLeft left; private final MoveRight right;
    private final KeyAdapter adapter;

    public InputHandler(Hero hero, KeyAdapter adapter) {
        this.adapter = adapter;
        up = new MoveUp(hero);
        down = new MoveDown(hero);
        left = new MoveLeft(hero);
        right = new MoveRight(hero);
    }

    public void attach(Scene scene){
        scene.setOnKeyPressed(e -> keys.add(e.getCode().toString()));
        scene.setOnKeyReleased(e -> keys.remove(e.getCode().toString()));
    }

    public void update(double dt){
        boolean goUp=false, goDown=false, goLeft=false, goRight=false;

        for (String k : keys) {
            var gk = adapter.toGameKey(k);
            if (gk.isEmpty()) continue;
            GameKey key = gk.get();
            switch (key) {
                case UP -> goUp = true;
                case DOWN -> goDown = true;
                case LEFT -> goLeft = true;
                case RIGHT -> goRight = true;
            }
        }
        if (goUp) up.execute(dt);
        if (goDown) down.execute(dt);
        if (goLeft) left.execute(dt);
        if (goRight) right.execute(dt);
    }
}