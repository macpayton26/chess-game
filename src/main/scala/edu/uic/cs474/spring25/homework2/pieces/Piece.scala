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

////////////////////////////
// TODO
// - access modifers
// - comments
////////////////////////////

package edu.uic.cs474.spring25.homework2
package pieces

import board.*

/** Trait that all pieces implement.
  */
trait Piece(val color: Color):
  val whiteBackground = "\u001b[47m"
  val blackText = "\u001b[30m"
  val reset = "\u001b[0m"
  val baseSymbol: String
  //def symbol: String
  def symbol: String = color match
    case White => s"${whiteBackground}${blackText}$baseSymbol${reset}" //"♙"
    case Black => baseSymbol //"♟"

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

  protected def invalidPropertiesCheck(move: Move): Boolean
  protected def captureMove(move: Move, board: Board): Boolean
  protected def standardMove(move: Move, board: Board): Boolean
  def legalMoves(position: Position, board: Board): Seq[Move] = Seq[Move]()

  // Obvious issue: two pieces of the same color and type are considered equal; Pawn(a2) == Pawn(a3)
  override def equals(obj: Any): Boolean = 
    obj match
      case piece: Piece => this.color == piece.color && this.symbol == piece.symbol
      case _ => false
  end equals

  // toString
  override def toString: String = this.symbol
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
