package com.bondforge.persistence;

public class BondNotFoundException extends RuntimeException {

    public BondNotFoundException(String bondId) {
        super("Bond not found: " + bondId);
    }
}