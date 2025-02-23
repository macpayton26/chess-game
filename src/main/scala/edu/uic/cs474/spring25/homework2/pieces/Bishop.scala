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
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}B${reset}" //"♗"
    case Black => "B" //"♝"
  override def isValidMove(move: Move, board: Board): Boolean = 
    if !move.start.isValid || !move.end.isValid then false
    else if invalidPropertiesCheck() then false
    else if !diagonalMoveCheck() then false
    else if move.isCapture then captureMove()
    else standardMove()
    end if

    //////////////////////////////////////////////////
    // Bishop.isValidMove() helper functions
    //////////////////////////////////////////////////

    // Checks that the Bishop move is not declared with invalid properties
    def invalidPropertiesCheck(): Boolean = 
    // override def invalidPropertiesCheck(): Boolean =
      move.isCastle || move.isEnPassant || move.promotion != None
      // InvalidPropertiesError: "Bishops cannot castle, attack en passant, or be promoted."
    end invalidPropertiesCheck

    // Confirms move is diagonal
    def diagonalMoveCheck(): Boolean =
      Math.abs(move.end.file - move.start.file) == Math.abs(move.end.rank - move.start.rank)
      // InvalidMoveError: "Bishops may only move diagonally."
    end diagonalMoveCheck

    // Logic for a Bishop capture move
    def captureMove(): Boolean = 
    // override def captureMove(): Boolean =
      // Is your piece at end?
      board.getPieceAt(move.end) match
        case Some(piece) if move.color == piece.color => false // InvalidCaptureError: "You can't capture your own piece!"
        case None => false // InvalidCaptureError
        case _ => true
    end captureMove

    // Logic for a Bishop standard move
    def standardMove(): Boolean = 
    // override def standardMove(): Boolean = 
      board.getPieceAt(move.end) match
        case Some(piece) => false // InvalidMoveError: "Declare this as a capture move."
        case None => move.isPathClear(board) // InvalidMoveError: "There is a piece in your way."
    end standardMove

    false // Shouldn't get here, but compiler needed something
  end isValidMove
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
