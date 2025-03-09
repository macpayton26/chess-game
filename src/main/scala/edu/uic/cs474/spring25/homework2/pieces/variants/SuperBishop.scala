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
package pieces
package variants

import board.*

class SuperBishop private (color: Color) extends Bishop(color):
  override val baseSymbol: String = "S"

  override def isValidMove(move: Move, board: Board): Boolean = 
    val lateralMove = 
      (move.start.rank == move.end.rank) &&
      ((move.end.file == move.start.file + 1) || (move.end.file == move.start.file - 1))

    if invalidPropertiesCheck(move) then false
    else if !bishopMoveCheck(move) && !lateralMove then false
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
  end isValidMove

object SuperBishop extends HasStartingPosition:
  def apply(color: Color): SuperBishop =
    new SuperBishop(color)
  def getStartingPositions(color: Color): Position | Seq[Position] =
    color match
      case White => Seq(
        Position('c', 1), // queen side
        Position('f', 1)  // king side
      )
      case Black => Seq(
        Position('c', 8), // queen side
        Position('f', 8)  // king side
      )
end SuperBishop
