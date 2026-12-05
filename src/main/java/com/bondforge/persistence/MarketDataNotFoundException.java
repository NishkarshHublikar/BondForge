package com.bondforge.persistence;

public class MarketDataNotFoundException extends RuntimeException {

    public MarketDataNotFoundException(String message) {
        super(message);
    }
}