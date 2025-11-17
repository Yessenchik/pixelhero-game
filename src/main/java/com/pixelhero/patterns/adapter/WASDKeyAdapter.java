package com.pixelhero.patterns.adapter;

import java.util.Optional;

public class WASDKeyAdapter implements KeyAdapter {
    @Override
    public Optional<GameKey> toGameKey(String code) {
        return switch (code) {
            case "W" -> Optional.of(GameKey.UP);
            case "S" -> Optional.of(GameKey.DOWN);
            case "A" -> Optional.of(GameKey.LEFT);
            case "D" -> Optional.of(GameKey.RIGHT);
            default  -> Optional.empty();
        };
    }
}
