/** This file was originally created by Huy Truong, and edited by Austin
  * Mordahl.
  *
  * It is freely provided to students of CS 474, taught by Austin Mordahl, at
  * UIC in Spring 2025 to help start Homework 2.
  *
  * You are welcome to use and edit this code in your project, BUT YOU MUST
  * RETAIN THIS NOTICE AT THE TOP.
  *
  * You are neither permitted to distribute this code to anyone outside of the
  * class nor to include this code in a public repository.
  */

package edu.uic.cs474.spring25.homework2

import edu.uic.cs474.spring25.homework2.board.{Black, Position, White, Board, Move}
import edu.uic.cs474.spring25.homework2.exceptions.InvalidPositionError
import edu.uic.cs474.spring25.homework2.pieces.*
import munit.FunSuite

/** Hint: For many of these tests, it will likely be helpful to define a quick
  * way to set up a board a certain way, in order to test that different moves
  * and captures work as intended.
  */
class ChessTests extends FunSuite:
  /////////////////////////////////
  // Initialization Tests
  /////////////////////////////////
  test("Position validation"):
    Position('a', 1)
    intercept[InvalidPositionError](Position('i', 1))
    intercept[InvalidPositionError](Position('a', 0))

  test("Board is correctly initialized at the start of a game"):
    val board = Board(false)

    val expectedPositions = Map(
      Position('a', 8) -> Rook(Black), Position('d', 8) -> Queen(Black), Position('g', 8) -> Knight(Black),
      Position('b', 7) -> Pawn(Black), Position('e', 7) -> Pawn(Black), Position('h', 7) -> Pawn(Black),
      Position('c', 2) -> Pawn(White), Position('f', 2) -> Pawn(White),
      Position('c', 1) -> Bishop(White), Position('e', 1) -> King(White), Position('h', 1) -> Rook(White)
    )

    for ((position, piece) <- expectedPositions) {
      assertEquals(board.getPieceAt(position), Some(piece))
    }

    // Check that all other positions are empty
    for (file <- 'a' to 'h'; rank <- 3 to 6) {
      assertEquals(board.getPieceAt(Position(file, rank)), None)
    }

  //////////////////////////
  // Parsing Tests
  //////////////////////////
  given Board = Board(false)

  test("Parsing standard moves works."):
    val moveOpt = MoveParser.parse("e2-e4", White)
    assert(moveOpt.isDefined)
    val move = moveOpt.get
    assertEquals(move.start, Position('e', 2))
    assertEquals(move.end, Position('e', 4))
    assert(!move.isCapture)

  test("Parsing capture moves works."):
    val moveOpt = MoveParser.parse("Bh3xf5", Black)
    assert(moveOpt.isDefined)
    val move = moveOpt.get
    assertEquals(move.start, Position('h', 3))
    assertEquals(move.end, Position('f', 5))
    assert(move.isCapture)

  test("Parsing castling works."):
    // Test kingside castling for White
    val kingsideCastleWhiteOpt = MoveParser.parse("0-0", White)
    assert(kingsideCastleWhiteOpt.isDefined)
    val kingsideCastleWhite = kingsideCastleWhiteOpt.get
    assertEquals(kingsideCastleWhite.start, Position('e', 1))
    assertEquals(kingsideCastleWhite.end, Position('g', 1))
    assert(kingsideCastleWhite.isCastle)
    
    // Test queenside castling for Black
    val queensideCastleBlackOpt = MoveParser.parse("0-0-0", Black)
    assert(queensideCastleBlackOpt.isDefined)
    val queensideCastleBlack = queensideCastleBlackOpt.get
    assertEquals(queensideCastleBlack.start, Position('e', 8))
    assertEquals(queensideCastleBlack.end, Position('c', 8))
    assert(queensideCastleBlack.isCastle)

  test("Parsing en passant works"):
    // Test white en passant move
    val enPassantWhiteOpt = MoveParser.parse("e5xf6e.p.", White)
    assert(enPassantWhiteOpt.isDefined)
    val enPassantWhite = enPassantWhiteOpt.get
    assertEquals(enPassantWhite.start, Position('e', 5))
    assertEquals(enPassantWhite.end, Position('f', 6))
    assert(enPassantWhite.isCapture)
    assert(enPassantWhite.isEnPassant)

    // Test black en passant move
    val enPassantBlackOpt = MoveParser.parse("a4xb3e.p.", Black)
    assert(enPassantBlackOpt.isDefined)
    val enPassantBlack = enPassantBlackOpt.get
    assertEquals(enPassantBlack.start, Position('a', 4))
    assertEquals(enPassantBlack.end, Position('b', 3))
    assert(enPassantBlack.isCapture)
    assert(enPassantBlack.isEnPassant)

  test("Parsing promotions works"):
    // Test no promotion
    val noPromotionOpt = MoveParser.parse("e7-e8", White)
    assert(noPromotionOpt.isDefined)
    val noPromotion = noPromotionOpt.get
    assertEquals(noPromotion.start, Position('e', 7))
    assertEquals(noPromotion.end, Position('e', 8))
    assert(noPromotion.promotion.isEmpty)

    // Test white promotion to queen
    val whitePromotionQueenOpt = MoveParser.parse("a7-a8Q", White)
    assert(whitePromotionQueenOpt.isDefined)
    val whitePromotionQueen = whitePromotionQueenOpt.get
    assertEquals(whitePromotionQueen.start, Position('a', 7))
    assertEquals(whitePromotionQueen.end, Position('a', 8))
    assert(whitePromotionQueen.promotion.contains('Q'))

    // Test black promotion to knight
    val blackPromotionKnightOpt = MoveParser.parse("h2-h1N", Black)
    assert(blackPromotionKnightOpt.isDefined)
    val blackPromotionKnight = blackPromotionKnightOpt.get
    assertEquals(blackPromotionKnight.start, Position('h', 2))
    assertEquals(blackPromotionKnight.end, Position('h', 1))
    assert(blackPromotionKnight.promotion.contains('N'))

  // Pawn Movement Tests
  test("Pawns may move one or two spaces forward from their starting spaces."):
    val board = Board(false)

    val whitePawn = board.getPieceAt(Position('e', 2)).get
    assert(!whitePawn.asInstanceOf[Pawn].hasMoved)
    assert(whitePawn.isValidMove(Move(Position('e', 2), Position('e', 3), White, isCapture = false), board))
    assert(whitePawn.isValidMove(Move(Position('e', 2), Position('e', 4), White, isCapture = false), board))

    val blackPawn = board.getPieceAt(Position('e', 7)).get
    assert(!blackPawn.asInstanceOf[Pawn].hasMoved)
    assert(blackPawn.isValidMove(Move(Position('e', 7), Position('e', 6), Black, isCapture = false), board))
    assert(whitePawn.isValidMove(Move(Position('e', 7), Position('e', 5), Black, isCapture = false), board))

  test("Pawns may only move one space foward after they have made a move."):
    ???

  test("Pawns may capture diagonally."):
    ???

  test("Pawns may *only* capture diagonally."):
    ???
  //////////////////////////////////    
  // Knight Movement Tests
  //////////////////////////////////
  test("Knights move as expected."):
    ???

  test("Knights can jump over pieces."):
    ???

  test("*Only* knights can jump over pieces"):
    ???
  
  //////////////////////////////////////
  // Additional Movement Tests
  //////////////////////////////////////

  test("Bishops can move diagonally."):
    ???

  test("Rooks can move forward/back and left/right"):
    ???

  test("Queens can move forward/back, left/right, and diagonally."):
    ???

  test("Kings may move one space in any direction."):
    ???

  test(
    "SuperBishops have all the moves of a bishop but can also move one space left or right."
  ):
    ???

  test(
    "Creeper kings explode their surroundings when they make their " +
      "first capture, and then transform into a standard king."
  ):
    ???

  /////////////////////////////
  // Castling Tests
  /////////////////////////////
  test("Kingside castle."):
    ???

  test("Queenside castle."):
    ???

  test("If a player is in check, the only legal moves take them out of check."):
    ???

  test("The game detects checkmates."):
    ???

  test("The game supports resigning."):
    ???

  test("The board is rendered properly."):
    ???

end ChessTests
