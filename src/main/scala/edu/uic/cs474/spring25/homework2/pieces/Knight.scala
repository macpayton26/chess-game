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
import exceptions.{InvalidPositionError}

final class Knight private (color: Color) extends Piece(color):
  override val baseSymbol: String = "N"
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}$baseSymbol${reset}" //"♘"
    case Black => baseSymbol //"♞"

  override def isValidMove(move: Move, board: Board): Boolean = 
    //////////////////////////////////////////////
    // Knight.isValid() helper functions
    //////////////////////////////////////////////    
    // Confirms that the knight is moving in the 'L' pattern
    def knightMoveCheck(): Boolean =
      val fileDiff = Math.abs(move.end.file - move.start.file)
      val rankDiff = Math.abs(move.end.rank - move.start.rank)
      (fileDiff == 2 && rankDiff == 1) || (fileDiff == 1 && rankDiff == 2)
      // InvalidMoveError: "Knights may only move in an 'L' pattern: 2 spaces either horizontally or vertically" + 
      //                   "and 1 space either vertically or horizontally (depending on prior choice)"
    end knightMoveCheck    

    ///////////////////////////////////////////////////
    // Knight.isValid() method implementation
    ///////////////////////////////////////////////////

    if invalidPropertiesCheck(move) then false
    else if !knightMoveCheck() then false
    else if move.isCapture then captureMove(move, board)
    else standardMove(move, board)
  end isValidMove

  override def invalidPropertiesCheck(move: Move): Boolean =
    move.isCastle || move.isEnPassant || move.promotion != None 
    // InvalidPropertiesError: "Knights may not castle, attack en passant, or be promoted."
  end invalidPropertiesCheck

  override def captureMove(move: Move, board: Board): Boolean =
    board.getPieceAt(move.end) match
      case Some(piece) if move.color == piece.color => false
      case None => false
      case _ => true
  end captureMove

  override def standardMove(move: Move, board: Board): Boolean =
    board.getPieceAt(move.end) match
      case Some(piece) => false
      case None => true // Knights' paths don't need to be checked
  end standardMove

  override def legalMoves(position: Position, board: Board): Seq[Move] =
    val directions = Seq(
      (2, 1),   // 2 right, 1up
      (2, -1),  // 2right, 1down
      (-2, 1),  // 2left, 1up
      (-2, -1), // 2left, 1down
      (1, 2),   // 1right, 2up
      (1, -2),  // 1right, 2down
      (-1, 2),  // 1left, 2up
      (-1, -2)  // 1left, 2down
    )

    val moves = for {
      (fileStep, rankStep) <- directions
      step = 1 // Maximum distance a Knight can move in one direction
      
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

end Knight

object Knight extends HasStartingPosition:
  def apply(color: Color): Knight = new Knight(color)
  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Seq(
        Position('b', 1), // queen side
        Position('g', 1)  // king side
      )
      case Black => Seq(
        Position('b', 8), // queen side
        Position('g', 8)  // king side
      )
end Knight
