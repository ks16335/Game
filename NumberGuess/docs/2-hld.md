# High-Level Design: Number Game v1 (CLI)

## 1. Overview & Scope
* **Application Type:** Command-Line Interface (CLI) single-session game in Java using `STDIN` and `STDOUT`.
* **In Scope (v1):**
  * Secret target integer generated uniformly in `1..100`.
  * Difficulty levels: `EASY` (`10` chances), `MEDIUM` (`5` chances), `HARD` (`3` chances).
  * Directional hints (`higher` or `lower`) on non-matching valid guesses while chances remain.
  * Session termination upon matching the secret number (win) or exhausting chances (loss).
* **Out of Scope (v1):** Mid-game `restart`, mid-game `exit`, multi-user concurrency, and network/GUI layers.

---

## 2. Core Entities & Responsibilities

| Entity | Role in v1 | Key Responsibilities |
| :--- | :--- | :--- |
| **User** | CLI I/O Boundary | Wraps `STDIN` and `STDOUT`; reads level and guess inputs from the console; prints outbound messages to the console. |
| **GameController (`GC`)** | Session Orchestrator | Instantiates `User` and `Game`; drains outbound messages from `Game` and displays them via `User`; passes selected level and guess input to `Game`; drives the game loop until termination. |
| **Game** | Game Rules & State Owner | Initializes with default `EASY` level; holds game state and an outbound message queue; validates level and play invariants in order; evaluates guesses and updates win/loss/attempt state. |

---

## 3. Architectural Boundaries & Design Decisions
* **Boundary Isolation:** `GC` mediates all interaction between `User` (`STDIN`/`STDOUT`) and `Game` (state and rules). `Game` does not read `STDIN` or write `STDOUT` directly.
* **Outbound Message Queue:** `Game` enqueues status prompts, invariant errors, directional hints, and win/loss outcomes into an internal queue. `GC` polls/drains this queue and passes messages to `User` for display.
* **Raw Input Pass-Through:** `User` reads raw input lines from `STDIN` and routes them via `GC` to `Game`, allowing `Game` to perform the `validNumber` check (handling non-numeric text and out-of-range integers consistently).
* **Default Level & Handle Refresh:** `Game` starts with a default `EASY` level so state is valid immediately upon creation. Supplying the chosen level updates the configuration and returns the active game handle to `GC`.

---

## 4. Game State & Invariant Ordering

### Core `Game` State
* `secretNumber`: Target integer in `1..100`.
* `level`: Active difficulty (`EASY`, `MEDIUM`, or `HARD`) determining max/initial chances (`10`, `5`, or `3`).
* `remainingChances`: Current attempts left; decrements only on valid (`1..100`) non-matching guesses when chances remain.
* `gameEnded`: Boolean flag indicating whether the game has reached a terminal state (win or loss).
* `won`: Boolean flag indicating whether `secretNumber` was matched.
* `messageQueue`: Ordered queue of messages awaiting display by `GC`.

### Play Invariant Evaluation Order
When `GC` submits a guess to `Game`, `Game` evaluates rules in strict order:
1. **Game Ended Check:** If `gameEnded` is true, enqueue a game-over status message and make no state changes.
2. **Remaining Chances Check:** If `remainingChances` is `0`, set `gameEnded = true`, enqueue an out-of-chances message, and make no further state changes.
3. **Valid Number Check:** Verify the input parses as an integer within `1..100` (inclusive). If invalid (non-numeric, blank, or outside `1..100`), enqueue a validation error message without decrementing `remainingChances`.
4. **Attempt Decrement & Match Evaluation:**
   * Decrement `remainingChances` by `1`.
   * If `guess == secretNumber`: set `won = true` and `gameEnded = true`; enqueue a win message.
   * Else if `remainingChances > 0`: enqueue a hint (`higher` when `secretNumber > guess`, `lower` when `secretNumber < guess`) along with `remainingChances`.
   * Else (`remainingChances == 0`): set `gameEnded = true`; enqueue a loss message revealing `secretNumber`.

---

## 5. End-to-End Interaction Flow
1. **Initialize Session:** `GC` creates `User` and creates `Game` with default level `EASY`. `Game` enqueues the welcome message and level-selection prompt.
2. **Display Welcome & Level Prompt:** `GC` drains messages from `Game` and displays them through `User`.
3. **Configure Difficulty:** `GC` obtains level input from `User`, sends it to `Game`, and receives the updated game handle. If the level is invalid, `Game` enqueues an invalid-level message and `GC` re-prompts until a valid level is set; `Game` then sets chances (`10`, `5`, or `3`) and generates `secretNumber` in `1..100`.
4. **Guess Loop (`LABEL_A`):**
   * `Game` enqueues a prompt to enter a number between `1` and `100`.
   * `GC` drains and shows the prompt via `User`.
   * `GC` reads the guess input from `User` and passes it to `Game`.
   * `Game` runs the ordered invariant and match checks and enqueues resulting messages.
   * `GC` drains and displays all queued messages via `User`.
   * If `gameEnded` is false, loop back to `LABEL_A`; if true, exit the loop and end the session.

---

## 6. Edge Cases & Error Handling
* **Boundary Values (`1` and `100`):** Accepted as valid guesses and valid secret values.
* **Out-of-Range Integers (`< 1` or `> 100`):** Rejected by `validNumber` check; `remainingChances` does not decrement; error message is queued and `LABEL_A` repeats.
* **Non-Numeric or Empty Input:** Rejected by `validNumber` check; `remainingChances` does not decrement; error message is queued and `LABEL_A` repeats.
* **Final-Chance Guess:** A match on the last chance sets `won = true` and `gameEnded = true`; a mismatch sets `remainingChances = 0` and `gameEnded = true` (loss).
* **Empty Queue Drain:** `GC` stops draining once the queue is empty without error.