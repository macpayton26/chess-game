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

final class Queen private (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}Q${reset}" //"♕"
    case Black => "Q" //"♛"
  override def isValidMove(move: Move, board: Board): Boolean =
    if !move.start.isValid || !move.end.isValid then false
    else if invalidPropertiesCheck() then false
    else if !queenMoveCheck() then false
    else if move.isCapture then captureMove()
    else standardMove()
    end if

    /////////////////////////////////////////////////
    // Queen.isValidMove() helper functions
    /////////////////////////////////////////////////

    // Confirms that the Queen move is not declared with invalid properties
    def invalidPropertiesCheck(): Boolean = 
    // override def invalidPropertiesCheck
      move.isCastle || move.isEnPassant || move.promotion != None
      // InvalidPropertiesError: "Queens cannot castle, attack en passant, or be promoted."
    end invalidPropertiesCheck

    def queenMoveCheck(): Boolean = 
      diagonalMoveCheck() || nonDiagonalMoveCheck()
      
      def diagonalMoveCheck(): Boolean = 
        Math.abs(move.end.file - move.start.file) == Math.abs(move.end.rank - move.start.rank)
      end diagonalMoveCheck

      def nonDiagonalMoveCheck(): Boolean = 
        move.start.file == move.end.file ||
        move.start.rank == move.end.rank
      end nonDiagonalMoveCheck

      false
    end queenMoveCheck

    def captureMove(): Boolean =
    // override def captureMove(): Boolean =
      board.getPieceAt(move.end) match
        case Some(piece) if move.color == piece.color => false 
        case None => false
        case _ =>true
    end captureMove

    def standardMove(): Boolean = 
    // override def standardMove(): Boolean =
      board.getPieceAt(move.end) match
        case Some(piece) => false
        case None => move.isPathClear(board)
    end standardMove

    false
  end isValidMove
end Queen

object Queen extends HasStartingPosition:
  def apply(color: Color): Queen                     = new Queen(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Position('d', 1)
      case Black => Position('d', 8)
end Queen