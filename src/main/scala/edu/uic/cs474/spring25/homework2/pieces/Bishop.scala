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

class Bishop protected (color: Color) extends Piece(color):
  //whiteBackground
  //blackText
  //reset

  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}B${reset}" //"♗"
    case Black => "B" //"♝"
  override def isValidMove(move: Move, board: Board): Boolean = ???
end Bishop

object Bishop extends HasStartingPosition:
  def apply(color: Color): Bishop = new Bishop(color)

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
end Bishop
