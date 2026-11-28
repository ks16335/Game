# High-Level Design: Number Game v1 (CLI) — Revised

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
| **User** | CLI I/O Boundary | Wraps `STDIN` and `STDOUT`; reads level and guess inputs from the console; displays messages sent by `GC`. |
| **GameController (`GC`)** | Session Orchestrator | Instantiates `User` and `Game`; passes selected level and guess input to `Game`; receives high-level responses from `Game` and forwards messages to `User`; drives the game loop until termination. |
| **Game** | Game Rules & State Owner | Initializes with default `EASY` level; holds game state; validates level and play invariants in order; evaluates guesses and returns high-level outcome/message responses to `GC`. |

---

## 3. Architectural Boundaries & Design Decisions
* **Boundary Isolation:** `GC` mediates between `User` (`STDIN`/`STDOUT`) and `Game` (state and rules). `Game` does not read `STDIN` or write `STDOUT` directly.
* **Direct High-Level Response (No Message Queue):** Instead of maintaining an internal message queue to drain, `Game` returns a high-level outcome response (carrying outcome/status information and messages) directly to `GC` in response to each step. `GC` passes the messages to `User` to display. This reduces moving parts while preserving a clean path toward a REST/API response model later.
* **Tight Boundaries & Minimal Overhead:** Roles stay focused on interaction (`User`), orchestration (`GC`), and rules (`Game`), without extra event layers or speculative infrastructure.
* **Default Level & Handle Refresh:** `Game` starts with a default `EASY` level so state is valid immediately upon creation. Supplying the chosen level updates the configuration and returns the active game handle to `GC`.

---

## 4. Game State & Invariant Ordering

### Core `Game` State
* `secretNumber`: Target integer in `1..100`.
* `level`: Active difficulty (`EASY`, `MEDIUM`, or `HARD`) determining max/initial chances (`10`, `5`, or `3`).
* `remainingChances`: Current attempts left; decrements only on valid (`1..100`) non-matching guesses when chances remain.
* `gameEnded`: Boolean flag indicating whether the game has reached a terminal state (win or loss).
* `won`: Boolean flag indicating whether `secretNumber` was matched.

### Play Invariant Evaluation Order
When `GC` submits a guess to `Game`, `Game` evaluates rules in strict order:
1. **Game Ended Check:** If `gameEnded` is true, return a game-over response without changing state.
2. **Remaining Chances Check:** If `remainingChances` is `0`, set `gameEnded = true` and return an out-of-chances response without further state changes.
3. **Valid Number Check:** Verify the input is a valid integer within `1..100` (inclusive). If invalid (non-numeric, blank, or outside `1..100`), return a validation error response without decrementing `remainingChances`.
4. **Attempt Decrement & Match Evaluation:**
   * Decrement `remainingChances` by `1`.
   * If `guess == secretNumber`: set `won = true` and `gameEnded = true`; return a win response.
   * Else if `remainingChances > 0`: return a hint response (`higher` when `secretNumber > guess`, `lower` when `secretNumber < guess`) with remaining chances.
   * Else (`remainingChances == 0`): set `gameEnded = true`; return a loss response revealing `secretNumber`.

---

## 5. End-to-End Interaction Flow
1. **Initialize Session:** `GC` creates `User` and creates `Game` with default level `EASY`. `Game` provides the initial welcome and level-selection messages to `GC`, which displays them via `User`.
2. **Configure Difficulty:** `GC` obtains level input from `User`, sends it to `Game`, and receives the updated game handle along with status/confirmation messages for `User`. If invalid, `GC` re-prompts until a valid level is set; `Game` then sets chances (`10`, `5`, or `3`) and generates `secretNumber` in `1..100`.
3. **Guess Loop (`LABEL_A`):**
   * `GC` prompts `User` (via a guess prompt message) to enter a number between `1` and `100`.
   * `GC` reads the guess input from `User` and passes it to `Game`.
   * `Game` runs the ordered invariant and match checks and returns the high-level response/messages to `GC`.
   * `GC` passes the response messages to `User` for display.
   * If `gameEnded` is false, loop back to `LABEL_A`; if true, exit the loop and end the session.

---

## 6. Edge Cases & Error Handling
* **Boundary Values (`1` and `100`):** Accepted as valid guesses and valid secret values.
* **Out-of-Range Integers (`less than 1` or `greater than 100`):** Rejected by `validNumber` check; `remainingChances` does not decrement; validation message is returned via `GC` to `User` and `LABEL_A` repeats.
* **Non-Numeric or Empty Input:** Rejected by `validNumber` check; `remainingChances` does not decrement; validation message is returned via `GC` to `User` and `LABEL_A` repeats.
* **Final-Chance Guess:** A match on the last chance sets `won = true` and `gameEnded = true` (win); a mismatch sets `remainingChances = 0` and `gameEnded = true` (loss).
* **Empty or Missing Input:** Handled cleanly as invalid input without crashing the loop or decrementing remaining chances.