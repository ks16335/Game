package com.navat.apps.game.numberguess;

import java.util.List;

class Gamev1 implements Game {

    //state 
    private final int secretNumber;
    private int remainingChances;

    private boolean won = false;
    private boolean gameEnded = false;


    private Gamev1(Level level) {
        this.secretNumber = generateRandomNumber();
        this.remainingChances = level.maxChances();
    }

    static Game gameHandle(Level level) {        
        return new Gamev1(level);
    }

    private int generateRandomNumber() {
        return 43;
    }
    
    @Override
    public TurnResult play(int guess) {
        
        String message = null;

        if(guess < 1 || guess > 100 ){
            return new TurnResult(won, gameEnded, remainingChances,List.of(" Enter a number between 1 and 100 "));          
        }

        if(gameEnded){
            return new TurnResult(won, gameEnded, remainingChances,List.of(" Game Already Ended. Start a new game !"));          
        }

        if(remainingChances==0){
            gameEnded = true;  
            return new TurnResult(won, gameEnded, remainingChances,List.of("You have run out of chances. Start a new game !"));          
        }

        if ( guess == secretNumber) {
            won = true;
            gameEnded = true; 
            message = "Congratulations! You guessed the correct number in 4 attempts.";   
        } else if( guess > secretNumber ) {
            message = "Incorrect. The number is less than your guess";
        } else
            message = "Incorrect. The number is greater than your guess";

        
        --remainingChances;
        return new TurnResult(won, gameEnded, remainingChances,List.of(message));
    }
   

}