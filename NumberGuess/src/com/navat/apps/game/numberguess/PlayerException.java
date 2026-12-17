package com.navat.apps.game.numberguess;

class PlayerException extends Exception{

    PlayerException(String message) {
        super(message);
    }

    PlayerException(String message, Throwable throwable) {
        super(message, throwable);
    }


}

class MalformedInputException  extends PlayerException{

    MalformedInputException(String message) {
        super(message);
    }

    MalformedInputException(String message, Throwable throwable) {
        super(message, throwable);
    }
}

class InvalidLevelException extends PlayerException {

    InvalidLevelException(String message) {
        super(message);
    }

    InvalidLevelException(String message, Throwable throwable) {
        super(message, throwable);
    }
}