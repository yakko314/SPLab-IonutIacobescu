package com.example.gameguide.strategy;

/**
 * GoF Strategy interface for adjusting raw estimated completion minutes based on play mode.
 */
public interface TimeEstimateStrategy {

    int adjustMinutes(int rawMinutes);
}
