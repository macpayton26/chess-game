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
import exceptions.InvalidPositionError

final class Rook private (color: Color) extends Piece(color):
  override val baseSymbol: String = "R"
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}$baseSymbol${reset}" //"♖"
    case Black => baseSymbol //"♜"
  override def isValidMove(move: Move, board: Board): Boolean =
    ////////////////////////////////////////////////
    // Rook.isValidMove() helper functions
    ////////////////////////////////////////////////

    // Confirms that the move was declared only vertically or horizontally.
    def rookMoveCheck(): Boolean = 
      move.start.file == move.end.file ||
      move.start.rank == move.end.rank
    end rookMoveCheck

    // Only need to check castling in King.scala - we'll move the King and then place the Rook
    // def castleMove(): Boolean =
    // end castleMove
 
    //////////////////////////////////////////
    // Rook.isValidMove method logic
    //////////////////////////////////////////

    if invalidPropertiesCheck(move) then false
    else if !rookMoveCheck() then false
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
      case _ => move.isPathClear(board) // InvalidCaptureError: "There is a piece in your way."
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) => false // InvalidMoveError: "Declare this as a capture move."
      case None => move.isPathClear(board) // InvalidMoveError: "There is a piece in your way."
  end standardMove

  override def legalMoves(position: Position, board: Board): Seq[Move] =
    val directions = Seq(
      (0, 1),   // up
      (1, 0),   // right
      (0, -1),  // down
      (-1, 0),  // left
    )

    val moves = for {
      (fileStep, rankStep) <- directions
      step <- 1 to 7 // Maximum distance a King can move in one direction
      
      newPosition = try
        Some(position.shift(fileStep * step, rankStep * step))
      catch
        case _: InvalidPositionError => None
 
      if newPosition.isDefined
      move = Move(position, newPosition.get, color, isCapture = board.getPieceAt(newPosition.get).isDefined)
      if isValidMove(move, board)
    } yield move

    moves.toSeq
  end legalMoves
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