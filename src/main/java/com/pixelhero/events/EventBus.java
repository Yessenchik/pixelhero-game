package com.pixelhero.events;

import com.pixelhero.events.EventBus;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EventBus {
    private final List<Consumer<GameEvent>> listeners = new ArrayList<>();
    public void subscribe(Consumer<GameEvent> l) { listeners.add(l); }
    public void publish(GameEvent e) { for (var l : List.copyOf(listeners)) l.accept(e); }
}