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

final class Queen private (color: Color) extends Piece(color):
  override val baseSymbol: String = "Q"
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}$baseSymbol${reset}" //"♕"
    case Black => baseSymbol //"♛"
  override def isValidMove(move: Move, board: Board): Boolean =
    /////////////////////////////////////////////////
    // Queen.isValidMove() helper functions
    /////////////////////////////////////////////////

    def queenMoveCheck(): Boolean = 
      def diagonalMoveCheck(): Boolean = 
        Math.abs(move.end.file - move.start.file) == Math.abs(move.end.rank - move.start.rank)
      end diagonalMoveCheck

      def nonDiagonalMoveCheck(): Boolean = 
        move.start.file == move.end.file ||
        move.start.rank == move.end.rank
      end nonDiagonalMoveCheck

      diagonalMoveCheck() || nonDiagonalMoveCheck()
    end queenMoveCheck

    /////////////////////////////////////////////
    // Queen.isValidMove() method logic
    /////////////////////////////////////////////

    if invalidPropertiesCheck(move) then false
    else if !queenMoveCheck() then false
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
    end if
  end isValidMove

  override def invalidPropertiesCheck(move: Move): Boolean = 
    move.isCastle || move.isEnPassant || move.promotion != None
  end invalidPropertiesCheck

  override def captureMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) if move.color == piece.color => false 
      case None => false
      case _ => move.isPathClear(board)
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean =
    board.getPieceAt(move.end) match
      case Some(piece) => false
      case None => move.isPathClear(board)
  end standardMove  

  override def legalMoves(position: Position, board: Board): Seq[Move] =
    val directions = Seq(
      (0, 1),   // up
      (1, 1),   // up-right
      (1, 0),   // right
      (1, -1),  // down-right
      (0, -1),  // down
      (-1, -1), // down-left
      (-1, 0),  // left
      (-1, 1),  // up-left
    )

    val moves = for {
      (fileStep, rankStep) <- directions
      step <- 1 to 7 // Maximum distance a Queen can move in one direction
      
      newPosition = try
        Some(position.shift(rankStep * step, fileStep * step))
      catch
        case _: InvalidPositionError => None
 
      if newPosition.isDefined
      move = Move(position, newPosition.get, color, isCapture = board.getPieceAt(newPosition.get).isDefined)
      if isValidMove(move, board)
    } yield move

    moves.toSeq
  end legalMoves
end Queen

object Queen extends HasStartingPosition:
  def apply(color: Color): Queen                     = new Queen(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Position('d', 1)
      case Black => Position('d', 8)
end Queen