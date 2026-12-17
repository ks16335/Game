package com.navat.apps.game.numberguess;

interface Game {

    public TurnResult play(int guess);

    static Game gameHandle(Level level) {
        return Gamev1.gameHandle(level);
    }


    static String welcome() {
        return """
Welcome to the Number Guessing Game!
I'm thinking of a number between 1 and 100.
You have got few chances to guess the correct number, based on your difficulty level choice
        """;
    }

    static String levelPrompt() {
        return """
Please select the difficulty level:
1. Easy (10 chances)
2. Medium (5 chances)
3. Hard (3 chances)
Enter your choice:
        """;
    }

    static String basicPrompt() {
        return """
Enter a number between 1 and 100
        """;
    }

}