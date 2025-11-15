package com.pixelhero.patterns.adapter;

import java.util.Optional;

public interface KeyAdapter {
    Optional<GameKey> toGameKey(String rawKeyCodeString);
}
