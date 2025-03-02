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
// - access modifiers
// - comments
////////////////////////////

package edu.uic.cs474.spring25.homework2
package pieces

import board.*

final class Rook private (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}R${reset}" //"♖"
    case Black => "R" //"♜"
  override def isValidMove(move: Move, board: Board): Boolean =
    ////////////////////////////////////////////////
    // Rook.isValidMove() helper functions
    ////////////////////////////////////////////////

    // Confirms that the move was declared only vertically or horizontally.
    def rookMoveCheck(): Boolean = 
      move.start.file == move.end.file ||
      move.start.rank == move.end.rank
    end rookMoveCheck

    def castleMove(): Boolean =
      val kingSideCastle =
        move.color match
          case White => move.start == Position('h', 1) && move.end == Position('f', 1)
          case Black => move.start == Position('h', 8) && move.end == Position('f', 8)
        end match

      val queenSideCastle =
        move.color match
          case White => move.start == Position('a', 1) && move.end == Position('d', 1)
          case Black => move.start == Position('a', 8) && move.end == Position('d', 8)

      (kingSideCastle || queenSideCastle) && (board.getPieceAt(move.end) == None)
    end castleMove

    //////////////////////////////////////////
    // Rook.isValidMove method logic
    //////////////////////////////////////////

    if invalidPropertiesCheck(move) then false
    else if !rookMoveCheck() then false
    else if move.isCastle then castleMove()
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
    end if
  end isValidMove

  //////////////////////////////////////////////////
  // Piece.scala required helper functions
  //////////////////////////////////////////////////
  override def invalidPropertiesCheck(move: Move): Boolean = 
    move.isEnPassant || move.promotion != None
  end invalidPropertiesCheck

  override def captureMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) if move.color == piece.color => false // InvalidCaptureError: "You can't capture your own piece!"
      case None => false // InvalidCaptureError
      case _ => true
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) => false // InvalidMoveError: "Declare this as a capture move."
      case None => move.isPathClear(board) // InvalidMoveError: "There is a piece in your way."
  end standardMove
end Rook

/////////////////////////////
// Companion object
/////////////////////////////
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