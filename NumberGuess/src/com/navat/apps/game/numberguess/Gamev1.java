package com.navat.apps.game.numberguess;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.ArrayList;


class Gamev1 implements Game {


    private static final int MIN_SECRET = 1;
    private static final int MAX_SECRET = 100;
    
    //state 
    private final int secretNumber;
    private int remainingChances;

    private Gamev1(Level level) {
        this.secretNumber = generateRandomNumber();
        this.remainingChances = level.maxChances();
    }

    static Game gameHandle(Level level) {        
        return new Gamev1(level);
    }

    private int generateRandomNumber() {
        return ThreadLocalRandom.current().nextInt(MIN_SECRET, MAX_SECRET + 1);
    }
    
    @Override
    public TurnResult play(int guess) {
        
        Outcome outcome = Outcome.HINT;

        List<String> messages = new ArrayList<>();

        if(guess < MIN_SECRET || guess > MAX_SECRET ){
            messages.add("Enter a number between 1 and 100 ");
            return new TurnResult(Outcome.HINT, messages);          
        }

        if(remainingChances==0){
            messages.add("Game Already Ended. Start a new game ! ");
            return new TurnResult(Outcome.LOSS, messages);          
        }



        if ( guess == secretNumber) {
            messages.add("Congratulations! Your guess is correct! ");
            outcome = Outcome.WIN;
        } else if( guess > secretNumber )
            messages.add("Incorrect. The number is less than your guess");
        else
            messages.add("Incorrect. The number is greater than your guess");

        --remainingChances;

        if(remainingChances==0){
            outcome = Outcome.LOSS;
            messages.add("You have run out of chances. Start a new game !");
            messages.add("The number is " + secretNumber );          
        }
        return new TurnResult(outcome, messages);
    }
   

}