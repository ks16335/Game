package com.navat.apps.game.numberguess;

enum Level {
    EASY(10), MEDIUM(5), HARD(3);

    // final prevents accidental mutation
    private final int maxChances;

    // constructors are implicitly private in enum
    Level(int maxChances) {
        this.maxChances = maxChances;
    }

    public int maxChances() {
        return maxChances;
    }

    //add lookup method to map the Users inout to level
    //TBD
}

enum Outcome {
    HINT,
    WIN,
    LOSS
}