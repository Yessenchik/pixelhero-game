package com.pixelhero.patterns.command;

@FunctionalInterface
public interface Command { void execute(double dt); }