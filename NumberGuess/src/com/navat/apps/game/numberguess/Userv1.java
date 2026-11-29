package com.navat.apps.game.numberguess;

import java.util.Scanner;

class Userv1 implements User {

    private final Scanner scanner = new Scanner(System.in);

    static User userHandle() {    
        return new Userv1();
    }

    private Userv1() {}

    @Override
    public int guess() throws MalformedNumberException {

        int retries = 0;
        final int maxRetry = 3;

        do{
            try {
                ++retries; 
                return Integer.parseInt(scanner.nextLine().trim());
            } catch(Exception ex) {
                
            }
        } while(retries < maxRetry);

        throw new MalformedNumberException("Enter a valid number Ex: 55, 45, 23");
    }

    @Override
    public void display(String message) {
        System.out.println(message);            
    }

    @Override
    public Level gameLevel() throws MalformedNumberException{
        
        int retries = 0;
        final int maxRetry = 3;
        boolean levelYetFetched = true;
        Level level = null;
        do{
            try {
                ++retries;  
                int lvl = Integer.parseInt(scanner.nextLine().trim());  

                switch(lvl) {
                case 1:
                    return Level.EASY;
                case 2:
                    return Level.MEDIUM;
                case 3:
                    return Level.HARD;
                 default:
                    break;
                }
            } catch(Exception ex) {}
        } while( levelYetFetched &&  retries < maxRetry  )  ;  
        
        throw new MalformedNumberException("Enter a valid number 1 or 2 or 3");
    }

}