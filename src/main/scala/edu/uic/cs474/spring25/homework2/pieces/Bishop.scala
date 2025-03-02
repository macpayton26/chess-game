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

//////////////////////////
// TODO
// - access modifiers
// - comments
//////////////////////////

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
    //////////////////////////////////////////////////
    // Bishop.isValidMove() helper functions
    //////////////////////////////////////////////////

    // Confirms move is diagonal
    def bishopMoveCheck(): Boolean =
      Math.abs(move.end.file - move.start.file) == Math.abs(move.end.rank - move.start.rank)
      // InvalidMoveError: "Bishops may only move diagonally."
    end bishopMoveCheck

    ///////////////////////////////////////////////////////
    // Bishop.isValidMove() method implementation
    ///////////////////////////////////////////////////////

    if invalidPropertiesCheck(move) then false
    else if !bishopMoveCheck() then false
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
    end if
  end isValidMove

  override def invalidPropertiesCheck(move: Move): Boolean = 
    move.isCastle || move.isEnPassant || move.promotion != None
    // InvalidPropertiesError: "Bishops cannot castle, attack en passant, or be promoted."
  end invalidPropertiesCheck

  override def captureMove(move: Move, board: Board): Boolean =
    board.getPieceAt(move.end) match
      case Some(piece) if move.color == piece.color => false // InvalidCaptureError: "You can't capture your own piece!"
      case None => false // InvalidCaptureError
      case _ => true
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) => false
      case None => move.isPathClear(board) // InvalidMoveError: "There is a piece in your way."
  end standardMove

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
