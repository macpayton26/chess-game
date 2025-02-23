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

class King protected (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}K${reset}"//"♔"
    case Black => "K" //"♚"
  override def isValidMove(move: Move, board: Board): Boolean = ???
  final def isInCheck(board: Board): Boolean                  = ???
  final def isInCheckmate(board: Board): Boolean =
    assert(this.isInCheck(board))
    ???
end King

object King extends HasStartingPosition:
  def apply(color: Color): King                      = new King(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Position('e', 1)
      case Black => Position('e', 8)
end King