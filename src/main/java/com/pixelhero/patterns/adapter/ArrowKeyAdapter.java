package com.pixelhero.patterns.adapter;

import java.util.Optional;

public class ArrowKeyAdapter implements KeyAdapter {
    @Override
    public Optional<GameKey> toGameKey(String code) {
        return switch (code) {
            case "UP"    -> Optional.of(GameKey.UP);
            case "DOWN"  -> Optional.of(GameKey.DOWN);
            case "LEFT"  -> Optional.of(GameKey.LEFT);
            case "RIGHT" -> Optional.of(GameKey.RIGHT);
            default      -> Optional.empty();
        };
    }
}