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

class Pawn protected (color: Color) extends Piece(color):
  var hasMoved = false // Mutable: will need to be changed to true once an instance of Pawn has moved.

  override val baseSymbol: String = "p"
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}$baseSymbol${reset}" //"♙"
    case Black => baseSymbol //"♟"

  //////////////////////////////////////////////////////////////////////
  // isValidMove(): Confirms the move is valid for this piece.
  //////////////////////////////////////////////////////////////////////
  override def isValidMove(move: Move, board: Board): Boolean = 
    if invalidPropertiesCheck(move) then false
    else if move.promotion.exists(_ => true) then promotionCheck(move, board)
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
    end if
  end isValidMove

  /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  // invalidPropertiesCheck(): Confirms the move was not declared with any invalid properties for this piece.
  /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
  override def invalidPropertiesCheck(move: Move): Boolean =
    move.isCastle
    // InvalidPropertiesError: "Pawns may not castle."
  end invalidPropertiesCheck

  //////////////////////////////////////////////////////////////////////////////////
  // promotionCheck(): Confirms the move is a valid promotion declaration.
  //////////////////////////////////////////////////////////////////////////////////
  def promotionCheck(move: Move, board: Board): Boolean =
    val validPromotion: Boolean = 
      move.promotion match
        case Some(p) if "QRBN".contains(p) => true
        case Some(_) => false
        case None => false // No promotion was declared, so it is invalid.
      end match
    
    val validMove = 
      if move.isCapture then captureMove(move, board)
      else standardMove(move, board)
      end if
    
    val validEnd = 
      move.color match
        case White => move.end.rank == 8
        case Black => move.end.rank == 1
      end match

    validPromotion && validMove && validEnd
  end promotionCheck

  ////////////////////////////////////////////////////////////////////////////////
  // captureMove(): Confirms the move is a valid capture for this piece.
  ////////////////////////////////////////////////////////////////////////////////
  override def captureMove(move: Move, board: Board): Boolean =
    board.getPieceAt(move.end) match
      case Some(piece) if move.color == piece.color => false
      case None if move.isEnPassant => enPassantCheck(move, board)
      case None => false
      case _ => pawnCaptureMoveCheck(move)
  end captureMove

  private def enPassantCheck(move: Move, board: Board): Boolean =
    val capturedPawnPosition = move.color match
      case White => move.end.shift(0, -1)
      case Black => move.end.shift(0, 1)

    val validCapturePosition = move.color match
      case White => capturedPawnPosition.rank == 5 // a black pawn being captured en passant by a white pawn will be at rank 5
      case Black => capturedPawnPosition.rank == 4 // a white pawn being captured en passant by a black pawn will be at rank 4

    board.getPieceAt(capturedPawnPosition) match
      case Some(pawn: Pawn) if pawn.color != move.color => 
        if !validCapturePosition then false
        else pawnCaptureMoveCheck(move)
        end if
      case _ => false
  end enPassantCheck

  private def pawnCaptureMoveCheck(move: Move): Boolean =
    val colorStep = move.color match
      case White => 1
      case Black => -1
    
    // check if pawns are on the edges
    try
      move.start.file match
        case 'a' => move.end == move.start.shift(1, 1 * colorStep)
        case 'h' => move.end == move.start.shift(-1, 1 * colorStep)
        case _ => move.end == move.start.shift(-1, 1 * colorStep) ||
                  move.end == move.start.shift(1, 1 * colorStep)
    catch
      case _: InvalidPositionError => false
  end pawnCaptureMoveCheck

  /////////////////////////////////////////////////////////////////////////////////////////////////////
  // standardMove(): Confirms the move is a valid standard (non-capture) move for this piece.
  /////////////////////////////////////////////////////////////////////////////////////////////////////
  override def standardMove(move: Move, board: Board): Boolean =
    if board.getPieceAt(move.end) != None then false
    else if this.hasMoved then
      move.color match
        case White => move.end == move.start.shift(0, 1)
        case Black => move.end == move.start.shift(0, -1)
    else
      // Need to check if there is a piece in the way of movement
      move.color match
        case White => 
          move.end == move.start.shift(0, 1) ||
          (move.end == move.start.shift(0, 2) && move.isPathClear(board))
        case Black =>
          move.end == move.start.shift(0, -1) ||
          (move.end == move.start.shift(0, -2)&& move.isPathClear(board))
    end if
  end standardMove

   override def legalMoves(position: Position, board: Board): Seq[Move] =
    // Directions in which a pawn can move
    val directions = Seq(
      (0, 1),   // forward
      (1, 1),   // forward-right
      (-1, 1)   // forward-left
    )

    val colorStep = 
      this.color match
        case White => 1
        case Black => -1         
      end match

    val moves = for {
      (fileStep, rankStep) <- directions
      //step <- 1 to 2 // Maximum distance a Pawn can move in one direction
      step <- if this.hasMoved then Seq(1) else (1 to 2)
      
      newPosition = try
        if fileStep == 0 then
          Some(position.shift(fileStep, rankStep * colorStep * step))
        else
          Some(position.shift(fileStep, rankStep * colorStep))
      catch
        case _: InvalidPositionError => None
 
      if newPosition.isDefined
      move = Move(position, newPosition.get, color, isCapture = board.getPieceAt(newPosition.get).isDefined)
      if isValidMove(move, board)
    } yield move

    moves.toSeq
  end legalMoves 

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