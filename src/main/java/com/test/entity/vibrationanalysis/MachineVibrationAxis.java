package com.test.entity.vibrationanalysis;

/**
 * Machine-relative direction for a vibration channel after mounting.
 * <p>
 * Triaxial MEMS packages expose chip axes (often X/Y/Z); on site you map each
 * wired column to the machine frame (ISO&nbsp;10816-style): shaft {@link #AXIAL},
 * {@link #VERTICAL}, {@link #HORIZONTAL} (perpendicular to shaft in the horizontal plane),
 * or {@link #RADIAL} / {@link #TANGENTIAL} where useful. Use {@link #UNKNOWN} when not set.
 */
public enum MachineVibrationAxis {
    AXIAL,
    VERTICAL,
    HORIZONTAL,
    RADIAL,
    TANGENTIAL,
    UNKNOWN
}
