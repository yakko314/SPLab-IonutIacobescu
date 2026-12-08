package com.example.gameguide.strategy;

import org.springframework.stereotype.Component;

/**
 * Standard strategy returning raw estimated minutes unchanged.
 */
@Component("standard")
public class StandardEstimateStrategy implements TimeEstimateStrategy {

    @Override
    public int adjustMinutes(int rawMinutes) {
        return rawMinutes;
    }
}
