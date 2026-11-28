# Number Guessing Game

## Requirements

* **CLI Interaction:** Run and play via the command line.
* **Game Setup:** Displays a welcome message and rules on start; the computer picks a random number between 1 and 100.
* **Difficulty Levels:** Users select Easy, Medium, or Hard to determine the number of guesses allowed.
* **Gameplay Loop:** Users submit guesses; the game responds if the target number is higher or lower, and ends upon a correct guess or zero remaining attempts.

## Sample Output

```text
Welcome to the Number Guessing Game!
I'm thinking of a number between 1 and 100.
Please select the difficulty level:
1. Easy (10 chances)
2. Medium (5 chances)
3. Hard (3 chances)
Enter your choice: 2
Great! You have selected the Medium difficulty level.
Let's start the game!
Enter your guess: 50
Incorrect! The number is less than 50.
Enter your guess: 25
Incorrect! The number is greater than 25.
Enter your guess: 35
Incorrect! The number is less than 35.
Enter your guess: 30
Congratulations! You guessed the correct number in 4 attempts.
```

## Bonus Features

* **Replayability:** Prompt users to play multiple rounds until they choose to quit.
* **Timer:** Track elapsed time per game.
* **Hints & High Scores:** Add a clue/hint system and save the lowest attempt counts per difficulty level.