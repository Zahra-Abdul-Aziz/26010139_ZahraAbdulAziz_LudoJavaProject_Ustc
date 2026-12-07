# Faculty Viva Preparation — Ludo Game

## Short project introduction
“My project is a desktop-based Ludo game developed using Java. I used Java Swing to create the graphical interface, OOP to separate the program into classes, and file handling to store user accounts, scores, game history, and saved games. A user can register or log in, choose the number of players, play against the computer or other people on the same computer, and save a game to continue later.”

## Explain each class in simple words

- **Main:** The starting point. It opens the login window.
- **User:** A small model class that holds a username and full name.
- **UserManager:** Checks registration information, prevents duplicate usernames, hashes passwords, and reads/writes the user file.
- **LoginFrame:** The first screen. It contains the login and registration forms.
- **Player:** Represents one player and remembers the positions of that player's four tokens.
- **GameLogic:** The brain of the game. It rolls the dice, checks which tokens can move, moves tokens, captures opponents, changes turns, and checks the winner.
- **BoardPanel:** Draws the Ludo board and tokens. It also checks which highlighted token the user clicked.
- **DicePanel:** Draws the dice dots for the current dice value.
- **GameFrame:** The main game screen. It connects buttons and board clicks to `GameLogic`, and displays messages and game information.
- **ScoreManager:** Reads and updates the leaderboard and appends completed games to the history file.

## OOP examples in this project

### Encapsulation
In `Player.java`, the token positions are private. The rest of the program uses `getPos()` and `setPos()` to read or change them. This protects the internal data from uncontrolled access.

### Inheritance
`BoardPanel extends JPanel`. This means BoardPanel is a specialized JPanel. It inherits panel functionality and adds its own board drawing by overriding `paintComponent()`.

### Polymorphism
`paintComponent(Graphics g)` is declared in Swing's component hierarchy and overridden in `BoardPanel` and `DicePanel`. The same method name produces different drawings depending on which panel is being painted.

### Abstraction
The GUI does not calculate all Ludo rules itself. It calls methods such as `game.getMovableTokens()` and `game.moveToken(token)`. The complex rule calculations remain hidden inside `GameLogic`.

### Composition
`GameLogic` contains a list of `Player` objects. Each Player contains four token positions. The game is built from smaller objects.

## File handling explanation
- **Registration:** `UserManager` uses `FileWriter(..., true)` to append a new user to `data/users.txt`, so existing accounts are not erased.
- **Login:** `BufferedReader` reads the file line by line. The saved password hash is compared with the hash of the entered password.
- **Leaderboard:** `ScoreManager` reads old scores into a `Map`, changes the games/wins values, and writes the updated values back to `scores.txt`.
- **History:** `FileWriter(..., true)` appends a new result to `history.txt`.
- **Save game:** `ObjectOutputStream` writes the current `GameLogic` object to a `.dat` file.
- **Load game:** `ObjectInputStream` reads that object back, restoring the game state.

## Likely viva questions

**Q: Why did you use Swing?**  
A: Swing provides Java GUI components such as JFrame, JPanel, JButton, JLabel and dialogs, so I could make a desktop game without an external GUI library.

**Q: What is the role of GameLogic?**  
A: It contains the rules and state of the game. It is kept separate from the GUI so the game rules are easier to maintain.

**Q: How does a token come out of the yard?**  
A: `canMove()` checks whether a token is in the yard. If its position is -1, it can move only when the dice value is 6.

**Q: How is a capture performed?**  
A: After a token moves to a track square, the program checks whether an opponent token is on the same absolute square. If the square is not safe, the opponent token is sent back to position -1 (the yard).

**Q: Why do you use `Serializable`?**  
A: It allows the current game object, including its players and token positions, to be written to a file and restored later.

**Q: What is the difference between save and history?**  
A: Save stores an unfinished game's current state so it can continue later. History stores a summary after a game has finished.

**Q: Does the project use inheritance?**  
A: Yes. The GUI classes inherit from Swing classes. For example, `BoardPanel` inherits from `JPanel` and overrides `paintComponent()`.

**Q: Does the project use polymorphism?**  
A: Yes. `BoardPanel` and `DicePanel` provide their own implementations of the inherited `paintComponent()` method.

**Q: Is this production-ready authentication?**  
A: No. It is a student project. It demonstrates password hashing, but a real system should use a salted password hashing algorithm designed for passwords.
