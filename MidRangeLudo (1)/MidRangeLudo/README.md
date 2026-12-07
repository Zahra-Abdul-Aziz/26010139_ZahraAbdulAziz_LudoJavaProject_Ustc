# Ludo Game — Mid-Level Java OOP Project

A desktop Ludo game built with **Java Swing**, object-oriented programming, custom board drawing, and file handling. It is intentionally kept at a mid-level: it has a real graphical interface and separate classes for each responsibility, without external libraries, databases, networking, or frameworks.

## Requirements
- JDK 11 or newer
- Visual Studio Code with Microsoft's **Extension Pack for Java** (optional, but recommended)
- No external JAR files are required

## Run in VS Code
1. Extract the ZIP file.
2. Open the `MidRangeLudo` folder in VS Code (the folder containing `src`).
3. Open `src/Main.java` and click **Run** above `main()`.

You can also run it from a terminal opened in this folder:

**Windows**
```bat
run.bat
```

**Linux / macOS**
```bash
chmod +x run.sh
./run.sh
```

Or compile manually:
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## How to play
1. Register an account, then log in. Or click **Play as Guest** to play without an account (guest games are not saved, and are not added to the leaderboard or history).
2. Choose 2, 3, or 4 players and select Computer or Local Multiplayer.
3. Press **Roll Dice**. When multiple tokens can move, click one of the highlighted tokens on the board.
4. A token leaves the yard on a 6. Rolling a 6, capturing an opponent, or reaching home gives another turn.
5. Start squares and star squares are safe. A token needs an exact dice roll to reach home.
6. The first player to bring all four tokens home wins.

## Features
- Swing login and registration screens, with a guest mode and Back buttons (register screen, first game setup, and leaving a game)
- SHA-256 password hashing (passwords are not stored as plain text)
- Custom 15 × 15 Ludo board drawn with Java 2D
- Four coloured players and four tokens per player
- 2–4 player games; computer opponent or local multiplayer
- Dice roll animation and highlighted legal token choices
- Token movement, safe squares, captures, extra turns and winner detection
- Save and load a game for the logged-in account
- Persistent leaderboard and recent game history

## Project structure
| File | Responsibility |
|---|---|
| `Main.java` | Starts the application on Swing's event-dispatch thread. |
| `User.java` | Stores a user's username and full name. |
| `UserManager.java` | Registers users, checks login details, and reads/writes `users.txt`. |
| `LoginFrame.java` | Displays the login and registration GUI. |
| `Player.java` | Stores a player's identity, colour, computer flag, and four token positions. |
| `GameLogic.java` | Contains the Ludo rules, dice, legal moves, captures, turns, and computer move selection. |
| `BoardPanel.java` | Draws the board and tokens and detects clicks on movable tokens. |
| `DicePanel.java` | Draws the dice face. |
| `GameFrame.java` | Main game window; connects the interface to game logic and handles user actions. |
| `ScoreManager.java` | Stores game statistics and game history. |

## Data storage
The `data` folder is created automatically beside the project when the application runs.

| File | Stored information | Technique |
|---|---|---|
| `data/users.txt` | Username, SHA-256 password hash, full name, registration date | `FileWriter` append + `BufferedReader` |
| `data/scores.txt` | Games played and wins | Read, update in a `Map`, then write back |
| `data/history.txt` | Completed game summaries | Append one line per game |
| `data/savegame_USERNAME.dat` | Full in-progress game state | Java object serialization |

Do not delete the `data` folder if you want to keep accounts, scores, history, and saved games. The save file is binary, so open it through the game's **Load Game** button rather than editing it in a text editor.

## OOP concepts to explain

### 1. Classes and objects
A class is a blueprint; an object is an instance. For example, `Player` is a class and each red/green/yellow/blue player is an object created with `new Player(...)`.

### 2. Encapsulation
The fields in `User`, `Player`, and `GameLogic` are private. Other classes use public methods such as `getName()`, `getPos()`, `setPos()`, and `rollDice()` instead of directly changing the internal data.

### 3. Abstraction
`GameLogic` hides the detailed rules. `GameFrame` can call `rollDice()`, `getMovableTokens()`, and `moveToken()` without repeating the movement and capture calculations.

### 4. Composition (has-a relationship)
`GameLogic` has a `List<Player>`. A `Player` has an array of four token positions. This shows objects working together to form a larger object.

### 5. Inheritance
`LoginFrame`, `GameFrame`, `BoardPanel`, and `DicePanel` extend Swing classes such as `JFrame` and `JPanel`. They reuse the existing behaviour and customize it for this game.

### 6. Polymorphism / method overriding
`BoardPanel` and `DicePanel` override `paintComponent(Graphics g)` to draw their own visuals. Java calls the overridden method for the actual panel object.

## How the program works (high level)
1. `Main` opens `LoginFrame`.
2. `LoginFrame` calls `UserManager` to register or authenticate the user.
3. Successful login opens `GameFrame`.
4. `GameFrame` creates the players and a `GameLogic` object.
5. `BoardPanel` displays the positions held by the `Player` objects in `GameLogic`.
6. Button clicks and board clicks call methods in `GameLogic`; then the board is repainted.
7. At the end of a game, `ScoreManager` updates the score and history files.

## Notes
- This is an educational project, not a production authentication system. SHA-256 is used to demonstrate hashing; real applications should use a password-specific salted key-derivation algorithm.
- The game uses a simplified Ludo ruleset and a basic computer strategy.
- The GUI uses Swing's custom painting approach: `paintComponent()` draws the board, and `repaint()` requests an updated display.
