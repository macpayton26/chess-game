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

import board.*

final class Rook private (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}R${reset}" //"♖"
    case Black => "R" //"♜"
  override def isValidMove(move: Move, board: Board): Boolean = ???
end Rook

object Rook extends HasStartingPosition:
  def apply(color: Color): Rook                      = new Rook(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Seq(
        Position('a', 1), // queen side
        Position('h', 1)  // king side
      )
      case Black => Seq(
        Position('a', 8), // queen side
        Position('h', 8)  // king side
      )

end Rook