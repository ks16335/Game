package com.navat.apps.game.numberguess;

import java.util.Scanner;

class JavaConsolePlayer implements Player {

    private final Scanner scanner = new Scanner(System.in);
    private static final int MAX_ATTEMPTS = 3;

    static Player userHandle() {    
        return new JavaConsolePlayer();
    }

    private JavaConsolePlayer() {}

    @Override
    public int guess() throws MalformedNumberException {
        return readInt("Enter a valid number Ex: 55, 45, 23" );
    }

    @Override
    public void display(String message) {
        System.out.println(message);            
    }

    @Override
    public Level readLevelChoice() throws MalformedNumberException{
        
        String message = "Enter a valid choice 1 or 2 or 3";
        int lvl = readInt(message);

        switch(lvl) {
        case 1:
            return Level.EASY;
        case 2:
            return Level.MEDIUM;
        case 3:
            return Level.HARD;
        default:
            throw new MalformedNumberException(message);
        }

    }


    private int readInt(String errorMessage) throws MalformedNumberException{

        
        int attempts = 0;
    
        do{
            String rawInput = scanner.nextLine().trim();
            try {
                ++attempts; 
                return Integer.parseInt(rawInput);
            } catch(NumberFormatException ex) {
                if(attempts == MAX_ATTEMPTS)
                    throw new MalformedNumberException(errorMessage, ex);

                display(errorMessage);
            }
        } while(attempts < MAX_ATTEMPTS);

        throw new MalformedNumberException(errorMessage);
        
   
    }
}