package com.navat.apps.game.numberguess;

interface Game {

    static String welcome() {
        return """
Welcome to the Number Guessing Game!
I'm thinking of a number between 1 and 100.
You have 5 chances to guess the correct number.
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


}