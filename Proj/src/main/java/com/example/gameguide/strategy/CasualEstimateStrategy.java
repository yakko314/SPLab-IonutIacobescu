package com.example.gameguide.strategy;

import org.springframework.stereotype.Component;

/**
 * Casual strategy applying a 25% exploration buffer to raw estimated minutes.
 */
@Component("casual")
public class CasualEstimateStrategy implements TimeEstimateStrategy {

    @Override
    public int adjustMinutes(int rawMinutes) {
        return (int) Math.ceil(rawMinutes * 1.25);
    }
}
