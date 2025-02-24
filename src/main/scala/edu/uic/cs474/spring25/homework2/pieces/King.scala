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

class King protected (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}K${reset}"//"♔"
    case Black => "K" //"♚"
  override def isValidMove(move: Move, board: Board): Boolean =
    if !move.start.isValid || !move.end.isValid then false
    else if invalidPropertiesCheck() then false
    else if move.isCastle then castleMove()
    else if !kingMoveCheck() then false
    else if move.isCapture then captureMove()
    else standardMove()
    end if

    ////////////////////////////////////////////////
    // King.isValidMove() helper functions
    ////////////////////////////////////////////////

    // Confirms that the move is not passed with invalid properties
    def invalidPropertiesCheck(): Boolean = 
    //override def invalidPropertiesCheck(): Boolean = 
      move.isEnPassant || move.promotion != None
      // InvalidPropertiesError: "The King may not attack en passant or be promoted."
    end invalidPropertiesCheck

    // Confirms that the pieces are in the correct place for castling
    def castleMove(): Boolean = ???

    // Confirms that the declared move is valid for the piece (King)
    def kingMoveCheck(): Boolean =
      diagonalMoveCheck() || nonDiagonalMoveCheck()

      def diagonalMoveCheck(): Boolean = 
        (Math.abs(move.end.file - move.start.file) == Math.abs(move.end.rank - move.start.rank)) && 
        (Math.abs(move.end.file - move.start.file) == 1)
      end diagonalMoveCheck

      def nonDiagonalMoveCheck(): Boolean = 
        (move.start.file == move.end.file && ((move.end.rank == (move.start.rank + 1)) || (move.end.rank == (move.start.rank - 1)))) || 
        (move.start.rank == move.end.rank && ((move.end.file == (move.start.file + 1)) || (move.end.file == (move.start.file - 1))))
      end nonDiagonalMoveCheck

      false
    end kingMoveCheck

    // Confirms that a capture move is valid for the King
    def captureMove(): Boolean =
    //override def captureMove(): Boolean = 
      board.getPieceAt(move.end) match
        case Some(piece) if move.color == piece.color => false 
        case None => false
        case _ => !this.isInCheck(board) 
          // need to check for move.end
          // if King@move.end -> isInCheck() = true, return false;
          // if King@move.end -> isInCheck() = false, return true;
          // likely requires implementation of Move.scala to check future moves
    end captureMove

    def standardMove(): Boolean = 
    //override def standardMove(): Boolean = 
      board.getPieceAt(move.end) match
        case Some(piece) => false // InvalidMoveError: "Declare this move as an attack."
        case None => !this.isInCheck(board)
    end standardMove

    false
  end isValidMove

  final def isInCheck(board: Board): Boolean                  = ???
  final def isInCheckmate(board: Board): Boolean =
    assert(this.isInCheck(board))
    ???
end King

object King extends HasStartingPosition:
  def apply(color: Color): King                      = new King(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Position('e', 1)
      case Black => Position('e', 8)
end King