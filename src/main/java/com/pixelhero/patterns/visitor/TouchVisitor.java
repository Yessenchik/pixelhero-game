package com.pixelhero.patterns.visitor;

import com.pixelhero.world.*;

public interface TouchVisitor {
    void visit(Monster m);
    void visit(Boss b);
    void visit(Princess p);

    // keep optional/no-op so implementations aren’t forced to use them
    default void visit(Fireball f) {}
    default void visit(Hero h) {}
}