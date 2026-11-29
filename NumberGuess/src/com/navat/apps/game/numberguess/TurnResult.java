package com.navat.apps.game.numberguess;

import java.util.List;
record TurnResult(Outcome outcome, List<String> messages) {
    
    TurnResult {
        messages = List.copyOf(messages);
    }
}