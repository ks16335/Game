package com.navat.apps.game.numberguess;


class GameController {

    public static void main(String args[]) {
        new GameController().play();
    }

    private GameController() {
    }

    public void play() {

        //create
        User user = User.userHandle();
        
        //Game welcome message
        user.display(Game.welcome());

        //Game Level obtain from User
        user.display(Game.levelPrompt());

        

        try {
            //get the level from User
            Level level = user.gameLevel();

            //get the gameHandle
            Game gameHandle = Game.gameHandle(level);

            //user.display(gameHandle.toString());

            user.display(Game.basicPrompt());
            
            TurnResult result = null;
            do {
                int guess = user.guess();
                result = gameHandle.play(guess);
                for(String message: result.messages()) 
                    user.display(message);

            } while(!result.gameEnded());
            


        } catch(MalformedNumberException ex) {
            user.display(ex.getMessage());
        }

        
    }




}