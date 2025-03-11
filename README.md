[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/bc21aOuV)

### YOUTUBE LINK
https://www.youtube.com/watch?v=0S7H5hBLgYM


# Homework 2

Your task for this homework is to implement a command-line Chess game, using the OOP principles we have covered so far.

## Exercise 1 -- Standard Chess

Exercise 1 is simply to implement the standard rules of chess.

Your implementation for this exercise is expected to meet the following criteria:
- It is capable of printing an representation of the current state of the game to the console (like [this](./figs/exampleBoard.png)). Note that Unicode does provide chess piece characters, which you are welcome to use!
- It supports all standard moves, including:
  - Castling
  - En passant
  - Pawn Promotion
- If a player is in check, it should not allow the player to make illegal moves (i.e., the player in check may only move to get themselves out of check.)
- The game automatically ends if the player is in checkmate.
- It checks whether a given move is valid, and if it not, it alerts the user and prompts them for another move.
- It automatically ends the game when one player is in checkmate.
- It allows either player to resign by entering `resign` during their turn.
- It accepts moves in [long algebraic notation](https://en.wikipedia.org/wiki/Algebraic_notation_(chess)#Long_algebraic_notation).

You **do not** have to detect stalemates (i.e., games can go on infinitely).

### Long Algebraic Notation
Most moves are specified as follows:
  - (piece)(starting space)(move type)(ending space)(additional)
  - (piece) is one of the following (note that piece is omitted for pawns)
    - K: King
    - Q: Queen
    - R: Rook
    - B: Bishop
    - N: Knight
  - (starting space) and (ending space) are both two character strings; the first character is a letter referring to the column (file), and the second character is a number referring to the row (rank). From the white player's perspective, files begin with 'a' at the left side of the board. From the white player's perspective, ranks begin with 1 at their back row (i.e., a1 is white's kingside rook at the beginning of the game).
  - (move type) is:
    - '-' if the piece is moving without capturing.
    - 'x' if the piece is capturing another piece.
  - (additional): if the move is a pawn moving to the opposite side of the board, and thus getting promoted, the move is followed with a character indicating the piece the pawn is being promoted. For example, white's leftmost pawn becoming a queen could be denoted as `a7-a8Q`. If the move is a pawn capturing a piece via en passant, then the move should be followed by `e.p.`.
  - Example moves:
    - `g3-e3` (Black moves pawn from `g3` to `e3`).
    - `Bh3xf5` (Move bishop from `h3` to `f5`, capturing a piece on `f5`)
    - `e3xf4e.p.` (White moves a pawn from `e3` to `f4`, capturing the pawn on `e4` via en passant).
    - `Ra1-h1` (Move a rook across the board, from `a1` to `h1`).
The exception is for castling. A kingside castle is denoted by `0-0`, and a queenside castle is denoted by `0-0-0`.

Note that for *en passant*, the destination space is where the pawn is moving, not the space where the captured enemy pawn is.

**YOU ARE NOT EXPECTED TO IMPLEMENT AN AGENT TO PLAY CHESS. AGAIN, YOU ARE NOT EXPECTED TO IMPLEMENT AN AGENT TO PLAY CHESS. YOUR GAME IS EXPECTED TO SIMPLY ALTERNATE BETWEEN ACCEPTING WHITE AND BLACK MOVES.**

## Exercise 2 -- Chess++

For exercise 2, you are expected to implement new variants of existing pieces. When starting the application, it should prompt the user whether to use classic chess rules or this new variant, with the following replacement pieces:

### Probabilistic Pawn (Replaces the Pawn)
- Denoted as `#` in algebraic notation.
- It has the same movement range as a pawn, and may also perform en passant.
- After its move (including a capture), it may spontaneously change into another piece based on the following rules:
  - 85% chance of no change (remains a probabilistic pawn)
  - 5% chance of changing into a regular pawn
  - 3% chance of changing into a knight
  - 3% chance of changing into a bishop
  - 2% chance of changing into a rook
  - 2% chance of changing into a queen

### Creeper (Replaces the King)
- Denoted as `C` in algebraic notation.
- It has the same movement range as a king.
- After its first capture, it "explodes," wiping out all enemy pieces within the 3x3 area around the destination square, and then transforms into a regular king.
- An enemy king is in check if the Creeper can capture it on its next move, either by direct capture or by capturing another piece and exploding.
- The Creeper has the same rules for being in check as the standard king.

### Super Bishop (Replaces the Bishop)
- Denoted as `S` in algebraic notation.
- It may move diagonally, like a bishop. Alternatively, it may move one space to the left or right, in order to switch the space color that it is on.
- The lateral move may also capture a piece.

## Your Submission

Your submission is expected to comprise the following components:
1. Working, well-structured and well-documented code that implements the game as described above.
2. A comprehensive test suite using the [mUnit](https://scalameta.org/munit/) framework that demonstrates that you have met the requirements.
3. A link to a unlisted YouTube video showing you (and, if you want, a friend) playing the game.

At a minimum, I expect to see the following:
1. Design that follows the three pillars of OOP:
  - Encapsulation
    - Clearly defined classes that represent the entities in the game (pieces, the board itself, moves, etc.)
    - Appropriate use of access modifiers to limit the accessibility of methods and fields to only those entities that need them.
    - Use of (case) classes, (case) objects, and traits.
  - Inheritance
    - Appropriate type hierarchies that represent the relationships between entities in your design.
  - Polymorphism
    - Use of traits and abstract classes that define common behaviors of subtypes.
    - If appropriate, use of parametric polymorphism (i.e., generics).
2. Implementation that follow Scala best practices:
  - Preference of `vals` to `vars` (you won't automatically be penalized for using `vars`, but you should use them incredibly rarely and, at every usage of a `var`, you **must** explain in comments why you couldn't use immutable data. **THIS INCLUDES THE VARS IN THE STARTER CODE.** You are expected to think critically about how you can refactor the code to eliminate the use of `vars`).
  - Instance-specific methods in classes, and class-specific methods in companion objects (this includes using factory methods in the companion object rather than defining multiple constructors in your class).
  - Judicious usage of extension methods and contextual abstractions (these are very useful tools, but don't go crazy, I don't want to see you extending every type with a ton of methods or having every method take `using` parameters).

## Utilizing Code I Provide

On Blackboard, I have uploaded a starter `src` folder that you are free to use in your implementation.

While I have included lots of test case descriptions already, I encourage you to write more! It is good practice to (1) define the public interfaces, (2) write the test case to clarify exactly how you expect your code to work, and only then (3) filling in the methods to make your code pass your test cases.

**IMPORTANT**: Each .scala file in the starter code contains a usage notice at the top. While *you will not be penalized at all for using the starter code*, if you do end up using this code in any way, *even if you signficantly modify it*, you **must not** remove this notice from the top of the file. This is akin to how most open-source licenses allow you to use, modify, and rerelease code, but only under the same or similar license.

## The Help That is Available to You

The scope of this homework is quite a bit larger than Homework 1. Therefore, I recommend that you start immediately, and take advantage of the professor and TA's office hours. We are always happy to take a look at what you have so far and counsel you on how to proceed.



## QUESTIONS:


## SOURCES:
 - Regarding regex & parsing: "Beginning Scala 3", pp. 111-129 (focus pp. 128-129)
 - Regex: https://docs.scala-lang.org/tour/regular-expression-patterns.html


## CHANGE LOG - Mac
2025.02.22 - Added starting positions to all pieces for standard chess
           - Generated classic board with pieces at correct positions
           - Started Pawn.isValidMove()
           - Added InvalidCaptureError to ChessExceptions.scala

2025.02.23 - Work on Pawn.isValidMove():
              - Implemented two helper functions: Pawn.isValidMove().captureMove() and *.standardMove()
              - Broke Pawn.isValidMove() code down to make it more readable
           - Implemented Move.isPathClear() - utilized to check if a piece's path is clear for standard moves
           - Stepped away from Pawn.isValidMove, needing to implement:
              - isEnPassant handling
              - Promotion handling
           - Implemented Bishop.isValidMove()
           - Added InvalidMoveError and InvalidPropertiesError to ChessExceptions.scala
              - Note about unutilized errors: I'm adding comments about where the errors will go; before utilizing them,
                I want to make sure that the program works overall.
           - Attempted to declare Piece.isValidMove.captureMove() and Piece.isValidMove().standardMove() as helper functions
             which need to be overridden in every instance of a Piece subclass, but I was getting errors.
           - Implemented Knight.isValidMove()
           - Implemented Rook.isValidMove()
           - Implemented Queen.isValidMove()

2025.02.24 - Started King.isValidMove()
           - Implemented most of King.isValidMove()
              - Need to implement:
                  - isCastle()
                  - isInCheck(): utilized in captureMove() and standardMove()
           - Refactored pieces:
              - Moved invalidPropertiesCheck(), captureMove(), and standardMove() out of isValidMove() in Piece.scala,
                requiring them to be overridden in each individual piece.

2025.02.25 - Added equals() method to Position.scala
           - Added Regex inputPattern to Game.scala
           - Added piece: Piece as a field for Move

2025.02.27 - Removed piece: Piece field from Move - it was giving me an unintended error, and I feel I can utilize pieces elsewhere.
           - Added castle moves to parser
           - Implemented Pawn.enPassantCheck()
           - Thought through logic of Pawn.promotionCheck()

2025.02.28 - Implemented Pawn.promotionCheck()
           - Implemented King.castleMove()
           - Implemented Rook.castleMove()
           - Began implementation of King.isInCheck()

2025.03.01 - Refactored ChessTests.scala #1
              - Changed Position.isValid() to private
              - Required removing Move.start.isValid and Move.end.isValid calls from each piece
                - Redundant anyway
           - Implemented parsing tests in ChessTests.scala
           - Implemented Piece.equals()
           - Implemented initialization tests in ChessTests.scala
           - Began Board.makeMove()

2025.03.02 - Implemented simple Board.makeMove()
              - Still need to:
                  - handle Pawn.hasMoved
                  - handle capture moves
                  - handle castling moves
                  - check for checkmate after every move
                  - pawn promotion
           - Added TODO to each file
           - Progress on Board.makeMove(): have finished implementation of everything listed above
              - Need to implement King.isInCheckmate()
           - finished implementing King.isInCheckmate()
           - additional work on Board.makeMove()
              - Confirmed that the piece declared in the move is at the start position
           - Implemented Piece.validMove():
              - Returns list of valid moves for a given piece.

2025.03.03 - Started debugging classic

2025.03.04 - progress debugging classic