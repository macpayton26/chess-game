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
import exceptions.{KingMissingError, InvalidPositionError}
import variants.Creeper

class King protected (color: Color) extends Piece(color):
  override val baseSymbol: String = "K"

  override def isValidMove(move: Move, board: Board): Boolean =
    ////////////////////////////////////////////////
    // King.isValidMove() helper functions
    ////////////////////////////////////////////////

    // Confirms that the King is in the correct place for castling
    def castleMove(): Boolean = 
      val kingSideCastle: Boolean =
        val rank = move.color match
          case White => 1
          case Black => 8
        (move.start == Position('e', rank) && move.end == Position('g', rank)) && // confirms King is in right place 
        (board.getPieceAt(Position('h', rank)).exists(_.isInstanceOf[Rook]) && // confirms Rook is in right place
        (board.getPieceAt(Position('f', rank)) == None)) // confirms rook's square is empty

      val queenSideCastle: Boolean =
        val rank = move.color match
          case White => 1
          case Black => 8
        (move.start == Position('e', rank) && move.end == Position('c', rank)) && // confirms King is in right place 
        (board.getPieceAt(Position('a', rank)).exists(_.isInstanceOf[Rook]) && // confirms Rook is in right place
        (board.getPieceAt(Position('d', rank)) == None) && // confirms rook's end square is empty
        (board.getPieceAt(Position('b', rank)) == None)) // confirms rook's path is empty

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
        try
          (move.start.file == move.end.file && 
            ((move.end.rank == move.start.rank + 1) || 
             (move.end.rank == move.start.rank - 1))) || 
          (move.start.rank == move.end.rank && 
            ((move.end.file == move.start.file + 1) || 
             (move.end.file == move.start.file - 1)))
        catch
          case _: InvalidPositionError => false
        end try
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
      case _ => true
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean = 
    board.getPieceAt(move.end) match
      case Some(piece) => false
        // piece.color match
          // case this.color => InvalidMoveError: "Your piece is already there."
          // case _ => InvalidMoveError: "Declare this move as a capture."
      case None => true
  end standardMove

  // Returns all legal moves for the piece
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
    } yield {
      val newPosition = try
        Some(position.shift(fileStep, rankStep))
      catch
        case _: InvalidPositionError => None
 
      if newPosition.isDefined then
        val move = Move(position, newPosition.get, color, isCapture = board.getPieceAt(newPosition.get).isDefined)

        if isValidMove(move, board) then
          Some(move)
        else
          None
      else
        None
    }
 
    moves.flatten.toSeq
  end legalMoves

  ////////////////////////////////////////////////
  // CHECK AND CHECKMATE
  ////////////////////////////////////////////////

  // Is the King in check?
  def isInCheck(board: Board): Boolean =
    val kingPosition = board.pieces.find { case (_, piece) => piece == this }.map(_._1).getOrElse(
      throw new KingMissingError(s"${this.color} King is missing")
    )
 
    val creeperPosition: Option[Position] = board.pieces.find { case(_, piece ) => piece.isInstanceOf[Creeper] && piece.color != this.color }.map(_._1)

    // Check if any opponent piece can attack the king's position
    board.pieces.exists { 
      // Indrect check by explosion (Creeper)
 
      case (pos, piece) if piece.color == this.color && creeperPosition.isDefined => 
        val pieceNextToKing = Math.abs(kingPosition.file - pos.file) <= 1 && 
                              Math.abs(kingPosition.rank - pos.rank) <= 1
        val pieceNextToCreeper = Math.abs(creeperPosition.get.file - pos.file) <= 1 && 
                                 Math.abs(creeperPosition.get.rank - pos.rank) <= 1

        pieceNextToKing && pieceNextToCreeper // King is in check if a creeper is next to a piece next to it
      
      // case if piece.color != this.color && this.isInstanceOf[Creeper] && isCapture
        // If the move is a capture, it's this piece that's moving, this piece is creeper, and piece.color != this.color
          // If it's next to creeper at move.end, it will be sploded
          // else, resulting king could be in check
        // Creeper isn't in check if it's capture
      // Regular check
      case (pos, piece) if piece.color != this.color =>
        piece.isValidMove(Move(pos, kingPosition, piece.color, isCapture = true), board)
      case _ => false
    }
  end isInCheck

  // Is the King in checkmate?
  final def isInCheckmate(board: Board): Boolean =
    if !this.isInCheck(board) then false  
    else
      // Check if the king can move to any adjacent square to escape check
      val kingPosition = board.pieces.find { case (_, piece) => piece == this }.map(_._1).getOrElse(
        throw new KingMissingError(s"${this.color} King is missing")
      )

      val kingMoves = this.legalMoves(kingPosition, board)

      if kingMoves.exists(move => !this.isInCheck(board.makeMove(move).left.getOrElse(board))) then
        false

      // Is there another piece of King's color that can block the check or capture the checking piece?
      else if board.pieces.exists { case (pieceLocation, piece) => // King.scala:196
          if piece.color == this.color then
            println(s"$pieceLocation: ${piece.symbol}")
            val pieceMoves = piece.legalMoves(pieceLocation, board)

            pieceMoves.exists {move => // King.scala:200
              println(s"Legal move for ${piece.symbol} at $pieceLocation: $move")
              val newBoard = board.makeMove(move).left.getOrElse(board) // King.scala:201
              !this.isInCheck(newBoard)
            }
          else false
      } then false

      // The king can't move out of check and no other piece can move the king out of check
      else true
  end isInCheckmate
end King

object King extends HasStartingPosition:
  def apply(color: Color): King                      = new King(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Position('e', 1)
      case Black => Position('e', 8)
end King