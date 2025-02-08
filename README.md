# Homework 2

Your task for this homework is to implement a command-line Chess game.

## Exercise 1 -- Standard Chess

Exercise 1 is simply to implement the standard rules of chess.

Your implementation for this exercise is expected to meet the following criteria:
- It is capable of printing an ASCII representation of the current state of the game to the console (see test cases for the specific format I want).
- It supports all standard moves, including:
  - Castling
  - En passant
  - Pawn Promotion
- If a player is in check, it should not allow the player to make illegal moves (i.e., the player in check may only move to get themselves out of check.)
- It checks whether a given move is valid, and if it not, it alerts the user and prompts them for another move.
- It automatically ends the game when one player is in checkmate.
- It allows either player to resign by entering `resign` during their turn.
- It accepts moves in [long algebraic notation](https://en.wikipedia.org/wiki/Algebraic_notation_(chess)#Long_algebraic_notation).

### Long Algebraic Notation
Most moves are specified as follows:
  - <piece><starting space><move type><ending space><promotion>
  - <piece> is one of the following (note that piece is omitted for pawns)
    - K: King
    - Q: Queen
    - R: Rook
    - B: Bishop
    - N: Knight
  - <starting space> and <ending space> are both two character strings; the first character is a letter referring to the column (file), and the second character is a number referring to the row (rank). From the white player's perspective, files begin with 'a' at the left side of the board. From the white player's perspective, ranks begin with 1 at their back row (i.e., a1 is white's kingside rook at the beginning of the game).
  - <move type> is:
    - '-' if the piece is moving without capturing.
    - 'x' if the piece is capturing another piece.
  - <promotion>: if the move is a pawn moving to the opposite side of the board, and thus getting promoted, the move is followed with a character indicating the piece the pawn is being promoted to (if no promotion is taking place, then the promotion character is omitted). For example, white's leftmost pawn becoming a queen could be denoted as `a7-a8Q`.

The exception is for castling. A kingside castle is denoted by `0-0`, and a queenside castle is denoted by `0-0-0`.

Note that for *en passant*, the destination space is where the pawn is moving, not the space where the captured enemy pawn is.

Your implementation for this exercise is expected to meet the following criteria:
- It is capable of printing an ASCII representation of the current state of the game to the console. An example could look like [this](./figs/exampleBoard.png).
- It supports all standard moves, including:
  - Castling
  - En passant
  - Pawn Promotion
- If a player is in check, it should not allow the player to make illegal moves (i.e., the player in check may only move to get themselves out of check.)
- It checks whether a given move is valid, and if it not, it alerts the user and prompts them for another move.
- It automatically ends the game when one player is in checkmate.

**YOU ARE NOT EXPECTED TO IMPLEMENT AN AGENT TO PLAY CHESS. YOUR GAME IS EXPECTED TO SIMPLY ALTERNATE BETWEEN WHITE AND BLACK MOVES.**

## Exercise 2 -- Chess++

For exercise 2, you are expected to implement new variants of existing pieces. When starting the application, it should prompt the user 

### Probabilistic Pawn (Replaces the Pawn)
- Denoted as `#` in both algebraic notation and in the ASCII representation.
- It has the same movement range as a pawn, and may also perform en passant.
- After its move, it may spontaneously change into another piece based on the following rules:
  - 85% chance of no change (remains a probabilistic pawn)
  - 5% chance of changing into a regular pawn
  - 3% chance of changing into a knight
  - 3% chance of changing into a bishop
  - 2% chance of changing into a rook
  - 2% chance of changing into a queen

### Creeper (Replaces the King)
- Denoted as `C` in both algebraic notation and in the ASCII representation.
- It has the same movement range as a king.
- When capturing another piece, it "explodes," wiping out all enemy pieces within the 3x3 area around the destination square, and then transforms into a regular king.
- An enemy king is in check if the Creeper can capture it on its next move, either by direct capture or by capturing another piece and exploding.

### Super Bishop (Replaces the Bishop)
- Denoted as `S` in both algebraic notation and in the ASCII representation.
- It may move diagonally, like a bishop. Alternatively, it may move one space to the left or right, in order to switch the space color that it is on.

## Your Submission

Your submission is expected to comprise the following components:
1. Working, well-structured and well-documented code that implements the game as described above.
2. A comprehensive test suite using the [mUnit](https://scalameta.org/munit/) framework that demonstrates that you have met the requirements.
3. A link to a unlisted YouTube video showing you (and, if you want, a friend) playing the game.

At a minimum, I expect to see the following:
1. Classes that represent moves, , with appropriate inheritance strucutre.
