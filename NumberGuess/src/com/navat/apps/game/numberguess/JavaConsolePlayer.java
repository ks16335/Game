package com.navat.apps.game.numberguess;

import java.util.Scanner;
import java.util.Optional;

class JavaConsolePlayer implements Player {

    private final Scanner scanner = new Scanner(System.in);
    private static final int MAX_ATTEMPTS = 3;

    static Player playerHandle() {    
        return new JavaConsolePlayer();
    }

    private JavaConsolePlayer() {}

    @Override
    public int guess() throws MalformedInputException {
        return readInt("Enter a valid number Ex: 55, 45, 23" );
    }

    @Override
    public void display(String message) {
        System.out.println(message);
    }

    @Override
    public Level readLevelChoice() throws PlayerException{
        
        String message = "Enter a valid choice 1 or 2 or 3";
        

        int attempts = 0;
        while (attempts < MAX_ATTEMPTS) {         
             ++attempts;
            int lvl = readInt(message);

            Optional<Level> selected = switch(lvl) {
            case 1 -> Optional.of(Level.EASY);
            case 2 -> Optional.of(Level.MEDIUM);
            case 3 -> Optional.of(Level.HARD);
            default -> Optional.empty();
            };

            if(selected.isPresent())
                return selected.get();
            
            display(message);

        }
        throw new InvalidLevelException(message);

    }


    private int readInt(String errorMessage) throws MalformedInputException{

        
        int attempts = 0;
    
        do{
            String rawInput = scanner.nextLine().trim();
            try {
                ++attempts; 
                return Integer.parseInt(rawInput);
            } catch(NumberFormatException ex) {
                if(attempts == MAX_ATTEMPTS)
                    throw new MalformedInputException(errorMessage, ex);

                display(errorMessage);
            }
        } while(attempts < MAX_ATTEMPTS);

        throw new MalformedInputException(errorMessage);
        
   
    }
}