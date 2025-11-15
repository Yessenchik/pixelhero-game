package com.pixelhero.patterns.adapter;

import java.util.List;
import java.util.Optional;

public class UnifiedKeyAdapter implements KeyAdapter {
    private final List<KeyAdapter> adapters;
    public UnifiedKeyAdapter(KeyAdapter... adapters) { this.adapters = List.of(adapters); }

    @Override
    public Optional<GameKey> toGameKey(String code) {
        for (var a : adapters) {
            var r = a.toGameKey(code);
            if (r.isPresent()) return r;
        }
        return Optional.empty();
    }
}
