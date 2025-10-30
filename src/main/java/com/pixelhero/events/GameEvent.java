package com.pixelhero.events;

public sealed interface GameEvent permits GameEvent.MonsterDefeated, GameEvent.HeroHit, GameEvent.BossDefeated, GameEvent.PrincessSaved {
    record MonsterDefeated(int defeatedCount) implements GameEvent {}
    record HeroHit() implements GameEvent {}
    record BossDefeated() implements GameEvent {}
    record PrincessSaved() implements GameEvent {}
}