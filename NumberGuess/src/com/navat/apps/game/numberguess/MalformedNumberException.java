package com.navat.apps.game.numberguess;

class MalformedNumberException extends Exception {

    MalformedNumberException(String message) {
        super(message);
    }

    MalformedNumberException(String message, Throwable throwable) {
        super(message, throwable);
    }
}