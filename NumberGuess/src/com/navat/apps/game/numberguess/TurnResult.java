package com.navat.apps.game.numberguess;

import java.util.List;
record TurnResult(boolean won, boolean gameEnded, int remainingChances, List<String> messages) {
}