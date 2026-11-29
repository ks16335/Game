package com.navat.apps.game.numberguess;


class GameController {

    public static void main(String args[]) {
        new GameController().play();
    }

    private GameController() {
    }

    public void play() {

        //create user
        User user = User.userHandle();
        
        //get Game welcome message
        user.display(Game.welcome());
        user.display(Game.levelPrompt());

        //pass it to the User
        try {
        int guess = user.guess();
        } catch(MalformedNumberException ex) {
            
        }

        //get the level from User

        //send the level and get the game handler

        //do {
        //get Game's standard prompt message

        //collect the User's guess and play

        //check the Turnresult 
        //} while (nextChance)
           
        
    }




}