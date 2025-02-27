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
//import edu.uic.cs474.spring25.homework2.exceptions.InvalidCaptureError

class Pawn protected (color: Color) extends Piece(color):
  var hasMoved = false // Mutable: will need to be changed to true once an instance of Pawn has moved.
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}p${reset}" //"♙"
    case Black => "p" //"♟"

  override def isValidMove(move: Move, board: Board): Boolean = 
    if !move.start.isValid || !move.end.isValid then false
    else if invalidPropertiesCheck(move) then false
    else if move.promotion.exists("QRBN".contains(_)) then ??? // promotionCheck() - only want it throwing false if invalid
      // confirm that 1) captureMove OR standardMove is valid, 2) move.end.rank = A | H
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
    end if
  end isValidMove

  override def invalidPropertiesCheck(move: Move): Boolean =
    move.isCastle
    // InvalidPropertiesError: "Pawns may not castle."
  end invalidPropertiesCheck

  override def captureMove(move: Move, board: Board): Boolean =
    board.getPieceAt(move.end) match
      case Some(piece) if move.color == piece.color => false
      case None if move.isEnPassant => enPassantCheck(move, board)
      case None => false
      case _ => pawnCaptureMoveCheck(move)
  end captureMove

  def enPassantCheck(move: Move, board: Board): Boolean =
    val capturedPawnPosition = move.color match
      case White => move.end.shift(0, -1)
      case Black => move.end.shift(0, 1)

    val validCapturePosition = move.color match
      case White => capturedPawnPosition.rank == 5
      case Black => capturedPawnPosition.rank == 4

    board.getPieceAt(capturedPawnPosition) match
      case Some(pawn: Pawn) if pawn.color != move.color => 
        if !validCapturePosition then false
        else pawnCaptureMoveCheck(move)
        end if
      case _ => false
  end enPassantCheck

  def pawnCaptureMoveCheck(move: Move): Boolean =
    move.color match
      case White =>
        move.end == move.start.shift(1, -1) ||
        move.end == move.start.shift(1, 1)
      case Black =>
        move.end == move.start.shift(-1, -1) ||
        move.end == move.start.shift(-1, 1)
  end pawnCaptureMoveCheck

  override def standardMove(move: Move, board: Board): Boolean =
    if board.getPieceAt(move.end) != None then false else ()

    if this.hasMoved then
      move.color match
        case White => move.end == move.start.shift(1, 0)
        case Black => move.end == move.start.shift(-1, 0)
    else
      // Need to check if there is a piece in the way of movement
      move.color match
        case White => 
          move.end == move.start.shift(1, 0) ||
          (move.end == move.start.shift(2, 0) && move.isPathClear(board))
        case Black =>
          move.end == move.start.shift(-1, 0) ||
          (move.end == move.start.shift(-2, 0)&& move.isPathClear(board))
    end if
  end standardMove

/*   private def promotionCheck(move: Move): Boolean = 
    val valid = false
    
    move.promotion match
      case Some('Q') =>
      case Some('B') =>
      case Some('N') 

    valid */
end Pawn

object Pawn extends HasStartingPosition:
  def apply(color: Color): Pawn                      = new Pawn(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Seq[Position](
        Position('a', 2),
        Position('b', 2),
        Position('c', 2),
        Position('d', 2),
        Position('e', 2),
        Position('f', 2),
        Position('g', 2),
        Position('h', 2)
      )
      case Black => Seq[Position](
        Position('a', 7),
        Position('b', 7),
        Position('c', 7),
        Position('d', 7),
        Position('e', 7),
        Position('f', 7),
        Position('g', 7),
        Position('h', 7)
      )
end Pawn