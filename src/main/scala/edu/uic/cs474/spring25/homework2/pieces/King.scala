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
import exceptions.KingMissingError

class King protected (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}K${reset}"//"♔"
    case Black => "K" //"♚"
  override def isValidMove(move: Move, board: Board): Boolean =
    ////////////////////////////////////////////////
    // King.isValidMove() helper functions
    ////////////////////////////////////////////////

    // Confirms that the pieces are in the correct place for castling
    def castleMove(): Boolean = 
      val kingSideCastle =
        move.color match
          case White => move.start == Position('e', 1) && move.end == Position('g', 1)
          case Black => move.start == Position('e', 8) && move.end == Position('g', 8)
        end match

      val queenSideCastle =
        move.color match
          case White => move.start == Position('e', 1) && move.end == Position('c', 1)
          case Black => move.start == Position('e', 8) && move.end == Position('c', 8)

      // Is the castling move declared properly and is there nothing at the end?
      (kingSideCastle || queenSideCastle) && (board.getPieceAt(move.end) == None)
    end castleMove

    // Confirms that the declared move is valid for the piece (King)
    def kingMoveCheck(): Boolean =
      // Checks the diagonal movement is declared correctly
      def diagonalMoveCheck(): Boolean = 
        (Math.abs(move.end.file - move.start.file) == Math.abs(move.end.rank - move.start.rank)) && 
        (Math.abs(move.end.file - move.start.file) == 1)
      end diagonalMoveCheck

      // Confirms the horizontal or vertical movement is declared correctly 
      def nonDiagonalMoveCheck(): Boolean = 
        (move.start.file == move.end.file && ((move.end == move.start.shift(1, 0)) || (move.end == move.start.shift(-1, 0)))) || 
        (move.start.rank == move.end.rank && ((move.end == move.start.shift(0, 1)) || (move.end == move.start.shift(0, -1))))
      end nonDiagonalMoveCheck

      diagonalMoveCheck() || nonDiagonalMoveCheck()
    end kingMoveCheck

    //////////////////////////////////////////
    // King.isValidMove method logic
    //////////////////////////////////////////

    if invalidPropertiesCheck(move) then false
    else if move.isCastle then castleMove()
    else if !kingMoveCheck() then false
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
    end if
  end isValidMove

  // Confirms the move was not declared with any invalid properties for the piece
  override def invalidPropertiesCheck(move: Move): Boolean = 
    move.isEnPassant || move.promotion != None
  end invalidPropertiesCheck

  // Confirms that the capture move is valid
  override def captureMove(move: Move, board: Board): Boolean =
    board.getPieceAt(move.end) match
      case Some(piece) if move.color == piece.color => false 
      case None => false
      case _ => !this.isInCheck(move.end, board) 
        // need to check for move.end
        // if King@move.end -> isInCheck() = true, return false;
        // if King@move.end -> isInCheck() = false, return true;
        // likely requires implementation of Move.scala to check future moves
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) => false
      case None => !this.isInCheck(move.end, board)
  end standardMove

  final def isInCheck(kingPosition: Position, board: Board): Boolean =
/*     // Find the king's current position
    val kingPosition = board.pieces.find { case (_, piece) => piece == this }.map(_._1).getOrElse(
      throw new KingMissingError(s"${this.color} King is missing")
    )
 */
    // Check if any opponent piece can attack the king's position
    board.pieces.exists { 
      case (pos, piece) if piece.color != this.color =>
        piece.isValidMove(Move(pos, kingPosition, piece.color, isCapture = true), board)
      case _ => false
    }
  end isInCheck

  final def isInCheckmate(board: Board): Boolean =
    val kingPosition = board.pieces.find { case (_, piece) => piece == this }.map(_._1).getOrElse(
      throw new KingMissingError(s"${this.color} King is missing")
    )
    assert(this.isInCheck(kingPosition, board))
    ???
end King

object King extends HasStartingPosition:
  def apply(color: Color): King                      = new King(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Position('e', 1)
      case Black => Position('e', 8)
end King