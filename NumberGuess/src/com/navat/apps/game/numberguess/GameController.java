package com.navat.apps.game.numberguess;


class GameController {

    public static void main(String args[]) {
        new GameController().play();
    }

    private GameController() {
    }

    public void play() {

        //create
        Player player = Player.userHandle();
        
        //Game welcome message
        player.display(Game.welcome());

        //Game Level obtain from User
        player.display(Game.levelPrompt());

        

        try {
            //get the level from User
            Level level = player.readLevelChoice();

            //get the gameHandle
            Game gameHandle = Game.gameHandle(level);

            //user.display(gameHandle.toString());

            player.display(Game.basicPrompt());
            
            TurnResult result = null;
            do {
                int guess = player.guess();
                result = gameHandle.play(guess);
                for(String message: result.messages())
                player.display(message);

            } while(result.outcome() == Outcome.HINT);

        } catch(MalformedNumberException ex) {
            player.display(ex.getMessage());
        }

        
    }




}