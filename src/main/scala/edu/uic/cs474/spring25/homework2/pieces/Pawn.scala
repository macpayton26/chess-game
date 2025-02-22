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

class Pawn protected (color: Color) extends Piece(color):
  var hasMoved = false
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => "♙"
    case Black => "♟"
  override def isValidMove(move: Move, board: Board): Boolean = ???
end Pawn

object Pawn extends HasStartingPosition:
  def apply(color: Color): Pawn                      = new Pawn(color)
  def getStartingPositions: Position | Seq[Position] = ???
