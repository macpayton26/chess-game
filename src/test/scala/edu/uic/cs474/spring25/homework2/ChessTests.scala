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

import edu.uic.cs474.spring25.homework2.board.{Black, Position, White}
import munit.FunSuite

/** Hint: For many of these tests, it will likely be helpful to define a quick
  * way to set up a board a certain way, in order to test that different moves
  * and captures work as intended.
  */
class ChessTests extends FunSuite:
  test("Position validation"):
    assert(Position('a', 1).isValid)
    assert(!Position('i', 1).isValid)
    assert(!Position('a', 9).isValid)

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

  test("Parsing castling works"):
    ???

  test("Parsing en passant works"):
    ???

  test("Parsing promotions works"):
    ???

  test("Board is correctly initialized at the start of a game"):
    ???

  test("Pawns may move one or two spaces forward from their starting spaces."):
    ???

  test("Pawns may only move one space foward after they have made a move."):
    ???

  test("Pawns may capture diagonally."):
    ???

  test("Pawns may *only* capture diagonally."):
    ???

  test("Knights move as expected."):
    ???

  test("Knights can jump over pieces."):
    ???

  test("Kingside castle."):
    ???

  test("Queenside castle."):
    ???

  test("*Only* knights can jump over pieces"):
    ???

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

  test("If a player is in check, the only legal moves take them out of check."):
    ???

  test("The game detects checkmates."):
    ???

  test("The game supports resigning."):
    ???

  test("The board is rendered properly."):
    ???

end ChessTests
