package com.navat.apps.game.numberguess;

interface Player {

    static Player userHandle() {    
        return JavaConsolePlayer.userHandle();
    }

    Level readLevelChoice() throws MalformedNumberException; // User to enter 1 or 2 or 3
    int guess() throws MalformedNumberException; // User to guess the number 
    void display(String message); 

}