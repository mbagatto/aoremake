package io.github.aoremake.shared.model;

/*
 * Dónde está un jugador y hacia dónde mira.
 */
public record Pose(Position position, Direction facing) {}
