package com.navat.apps.game.numberguess;

enum Level {
    EASY(10), MEDIUM(5), HARD(3);

    private int maxChances;

    private Level(int maxChances) {
        this.maxChances = maxChances;
    }

    public int maxChances() {
        return maxChances;
    }
}