package com.navat.apps.game.numberguess;

interface User {

    static User userHandle() {    
        return Userv1.userHandle();
    }

    Level gameLevel() throws MalformedNumberException;
    int guess() throws MalformedNumberException;
    void display(String message); 

}