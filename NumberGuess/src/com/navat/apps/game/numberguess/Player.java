package com.navat.apps.game.numberguess;

interface Player {

    static Player playerHandle() {    
        return JavaConsolePlayer.playerHandle();
    }

    Level readLevelChoice() throws PlayerException; // User to enter 1 or 2 or 3
    int guess() throws MalformedInputException; // User to guess the number 
    void display(String message); 

}