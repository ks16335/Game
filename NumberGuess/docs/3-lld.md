# Low-Level Design: Number Game v1 (CLI)

## 1. Overview & Architectural Principles
* **Scope:** Command-Line Interface (CLI) single-session Number Guessing Game in Java (`STDIN` / `STDOUT`), designed with tight boundaries and minimal overhead so `Game` and `GameController` remain independent of console I/O mechanics and adaptable to a REST/API layer later.
* **Core Design Choices:**
  * **No Message Queue:** `Game` returns structured, immutable results (`TurnResult`) and welcome messages directly rather than buffering strings in an internal queue.
  * **Separation of Syntax vs. Rule Invariants:** Console integer parsing failures throw `MalformedNumberException` at the `User` boundary; game-rule and state violations throw `InvariantFailException` subclasses inside `Game`.
  * **Minimal v1 Overhead:** Defers mid-game `restart`, mid-game `exit`, persistence, and concurrency to keep v1 clean and direct.

---

## 2. Shared Domain Types

### `Level` (Enum)
* **Values & Max Chances:**
  * `EASY(10)`
  * `MEDIUM(5)`
  * `HARD(3)`
* **State & Accessor:**
  * `private final int maxChances;`
  * `public int maxChances()`

### `TurnResult` (Immutable Record)
* **Definition:** `public record TurnResult(boolean won, boolean gameEnded, int remainingChances, List<String> messages)`
* **Compact Constructor Invariant:** Normalizes `messages` via `List.copyOf(messages)` so callers cannot mutate internal message lists.

---

## 3. Entity `User` (`User` / `UserV1` / `CustomCLI`)

### Interface Contract (`User`)
* **Abstract Methods:**
  * `String name()` — Returns the user's `name` (backed by a `private` field on the implementation).
  * `print(...)` — Delegates directly to `STDOUT` (`System.out`) `print` semantics.
  * `println(...)` — Delegates directly to `STDOUT` (`System.out`) `println` semantics.
  * `int enterNumber() throws MalformedNumberException` — Reads an integer token from `STDIN` (`Scanner` integer semantics) and throws `MalformedNumberException` on non-integer or invalid input.
* **Static Factory Method:**
  * `static User userHandle()` — Delegates to `UserV1.userHandle()`.

### Implementation (`UserV1 extends CustomCLI implements User`)
* **State:**
  * `private String name;`
  * `private static final List<User> userList = new ArrayList<>();` (initialized at declaration, not inside constructors, so prior instances are not wiped).
* **Constructor & Factory:**
  * `private UserV1()` — Prevents direct external instantiation.
  * `static User userHandle()` — Creates `new UserV1()`, appends it to `userList`, and returns the `User` reference.
* **Base Class (`CustomCLI`):** Encapsulates `STDIN` / `STDOUT` mechanics (`Scanner` / `System.out` delegation) so `GameController` and `Game` never touch console streams directly.

---

## 4. Exception `MalformedNumberException`

* **Category:** `public class MalformedNumberException extends Exception` (checked exception forcing explicit handling at the call site).
* **State:** Inherited message and optional `cause`, plus optional immutable `private final String rawInput;` when captured.
* **Constructors:** Standard constructors (`()`, `(String message)`, `(String message, Throwable cause)`, `(Throwable cause)`).
* **Boundary Contract:**
  * Thrown by `User.enterNumber()` on non-integer input (`"abc"`, `"12.34"`, empty/blank input, integer overflow, or stream/token failure).
  * Does **not** fire for out-of-range integers (`less than 1` or `greater than 100`), which are syntactically valid `int` values handled by `Game`.

---

## 5. Entity `Game` (`Game` / `Gamev1`) & Invariant Exceptions

### Interface Contract (`Game`)
* `static Game gameHandle()` — Calls `Gamev1.build()` to return a `Game` initialized with `Level.EASY`.
* `List<String> welcomeMessages()` — Returns immutable startup/welcome and level-selection messages (`List.of(...)`).
* `Game setLevel(Level level)` — Returns a new `Game` instance configured with `level` and a fresh `secretNumber` in `1..100`.
* `TurnResult play(int guess) throws InvariantFailException` — Evaluates `guess` against ordered invariants and returns a `TurnResult`.

### Invariant Exception Hierarchy (`InvariantFailException`)
* **Base Class:** `public class InvariantFailException extends Exception` (checked exception; thrown without corrupting game state).
* **Subclasses:**
  1. `GameEndedException` — Thrown when `play(int guess)` is invoked after `gameEnded` is already `true`.
  2. `ElapsedChanceException` — Thrown when `remainingChances` is `0` (or `less than or equal to 0`) upon entering `play(int guess)`.
  3. `InvalidNumberException` — Thrown when `guess` is `less than 1` or `greater than 100` (leaves `remainingChances` unchanged).

### Implementation (`Gamev1 implements Game`)
* **State:**
  * `private final int secretNumber;` (`1..100`, generated via `ThreadLocalRandom.current().nextInt(1, 101)`)
  * `private final Level level;`
  * `private int remainingChances;`
  * `private boolean gameEnded;`
  * `private boolean won;`
* **Construction & Level Configuration:**
  * `private Gamev1(Level level, int secretNumber)` initializes `remainingChances = level.maxChances()`, `gameEnded = false`, and `won = false`.
  * `static Game build()` creates `new Gamev1(Level.EASY, randomSecret())`.
  * `setLevel(Level level)` validates non-null `level` and returns `new Gamev1(level, randomSecret())`.
* **Ordered `play(int guess)` Execution:**
  1. If `gameEnded` is `true`, throw `GameEndedException`.
  2. If `remainingChances <= 0`, set `gameEnded = true` and throw `ElapsedChanceException`.
  3. If `guess < 1 || guess > 100`, throw `InvalidNumberException` without decrementing `remainingChances`.
  4. Decrement `remainingChances`:
     * If `guess == secretNumber`: set `won = true`, `gameEnded = true`; return win `TurnResult`.
     * Else if `remainingChances > 0`: return hint (`higher` or `lower`) `TurnResult` with updated `remainingChances`.
     * Else (`remainingChances == 0`): set `gameEnded = true`; return loss `TurnResult` revealing `secretNumber`.

---

## 6. Entity `GameController` (`GameController`)

### Class Structure & Entry Point
* **Fields:** `private User user;`, `private Game game;`
* **Constructor:** `public GameController() {}`
* **Entry Point:** `public static void main(String[] args)` executes `new GameController().play();`.

### Session Flow (`void play()`)
1. Obtain `user = User.userHandle()` and `game = Game.gameHandle()`.
2. Display startup/welcome and level-selection messages through `user.println(...)`.
3. Read level choice via `user` (re-prompting on invalid level input) and refresh the handle via `game = game.setLevel(selectedLevel);`.
4. Run the guess loop (`do ... while (result == null || !result.gameEnded())`):
   * Read `int guess = user.enterNumber();` inside `try`.
   * On `MalformedNumberException`: print error via `user.println(...)` and continue without calling `game.play(...)`.
   * Call `result = game.play(guess);` and pass each message in `result.messages()` to `user.println(...)`.
   * On `InvariantFailException` (`InvalidNumberException`, `ElapsedChanceException`, `GameEndedException`): display `ex.getMessage()` via `user.println(...)`; exit loop if `ElapsedChanceException` or `GameEndedException` occurs.

---

## 7. Edge Cases & Error Boundaries
* **Boundary Values (`1` and `100`):** Valid inputs for both `secretNumber` and `guess`.
* **Malformed Input (`"abc"`, `"12.5"`, blank):** Caught as `MalformedNumberException` in `GameController`; `remainingChances` unchanged; re-prompts.
* **Out-of-Range Integer (`less than 1` or `greater than 100`):** Throws `InvalidNumberException`; `remainingChances` unchanged; re-prompts while `!result.gameEnded()`.
* **Final-Chance Guess:** Exact match sets `won = true` and `gameEnded = true`; mismatch sets `remainingChances = 0`, `won = false`, and `gameEnded = true` with secret reveal.
* **Post-Termination `play` Call:** Throws `GameEndedException` without mutating state.