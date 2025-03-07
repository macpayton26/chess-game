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
import exceptions.InvalidPositionError

class Bishop protected (color: Color) extends Piece(color):
  override val baseSymbol: String = "B"
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}$baseSymbol${reset}" //"♗"
    case Black => baseSymbol //"♝"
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
      case _ => move.isPathClear(board) // InvalidMoveError: "There is a piece in your way."
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) => false
      case None => move.isPathClear(board) // InvalidMoveError: "There is a piece in your way."
  end standardMove

  override def legalMoves(position: Position, board: Board): Seq[Move] =
    val directions = Seq(
      (1, 1),   // up-right
      (-1, 1),  // up-left
      (1, -1),  // down-right
      (-1, -1)  // down-left
    )

    val moves = for {
      (fileStep, rankStep) <- directions
      step <- 1 to 7 // Maximum distance a bishop can move in one direction
      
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
