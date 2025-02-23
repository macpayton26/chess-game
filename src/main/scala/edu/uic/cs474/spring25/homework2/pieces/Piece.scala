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

/** Trait that all pieces implement.
  */
trait Piece(val color: Color):
  val whiteBackground = "\u001b[47m"
  val blackText = "\u001b[30m"
  val reset = "\u001b[0m"
  def symbol: String

  /** Checks that a move is valid.
    *
    * @param move
    * @param board
    *   The current state of the board (needed to check for obstacles, for
    *   example)
    * @return
    *   True if the move is valid, False otherwise.
    */
  def isValidMove(move: Move, board: Board): Boolean
    //def invalidPropertiesCheck: Boolean | Every piece is going to have these, so I figured I would declare them as
    //def captureMove(): Boolean          | methods to be overridden, but it wasn't allowing me to do that.
    //def standardMove(): Boolean         | 
end Piece

/** Provides a `getStartingPositions` method to ease initial board construction.
  */
trait HasStartingPosition:
  /** Returns the starting position(s) of the piece. If the piece is unique
    * (i.e., king or queen), then this returns only one position. Otherwise, for
    * non-unique pieces, it will return all of their positions.
    */
  def getStartingPositions(color: Color): Position | Seq[Position]
end HasStartingPosition
