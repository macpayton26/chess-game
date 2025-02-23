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

final class Knight private (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}N${reset}" //"♘"
    case Black => "N" //"♞"
  override def isValidMove(move: Move, board: Board): Boolean = ???
end Knight

object Knight extends HasStartingPosition:
  def apply(color: Color): Knight                    = new Knight(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Seq(
        Position('b', 1), // queen side
        Position('g', 1)  // king side
      )
      case Black => Seq(
        Position('b', 8), // queen side
        Position('g', 8)  // king side
      )
end Knight
