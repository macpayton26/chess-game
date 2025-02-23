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

final class Knight private (color: Color) extends Piece(color):
  override def symbol: String = color match
    /* Note that these may need to be inverted if you are using a dark
     * background terminal. */
    case White => s"${whiteBackground}${blackText}N${reset}" //"♘"
    case Black => "N" //"♞"

  override def isValidMove(move: Move, board: Board): Boolean = 
    if !move.start.isValid || !move.end.isValid then false
    else if invalidPropertiesCheck() then false
    else if !knightMoveCheck() then false
    else if move.isCapture then captureMove()
    else standardMove()

    //////////////////////////////////////////////
    // Knight.isValid() helper functions
    //////////////////////////////////////////////
    
    // Confirms that the Knight move is not declared with invalid properties
    def invalidPropertiesCheck(): Boolean =
    // override def invalidPropertiesCheck(): Boolean =
      move.isCastle || move.isEnPassant || move.promotion != None 
      // InvalidPropertiesError: "Knights may not castle, attack en passant, or be promoted."
    end invalidPropertiesCheck

    // Confirms that the knight is moving in the 'L' pattern
    def knightMoveCheck(): Boolean =
      Math.abs(move.end.file) == Math.abs(move.end.rank + 1) || 
      Math.abs(move.end.rank) == Math.abs(move.end.file + 1)
      // InvalidMoveError: "Knights may only move in an 'L' pattern: 2 spaces either horizontally or vertically" + 
      //                   "and 1 space either vertically or horizontally (depending on prior choice)"
    end knightMoveCheck    

    // Logic for a Knight capture move
    def captureMove(): Boolean = 
    // override def captureMove(): Boolean =
      board.getPieceAt(move.end) match
        case Some(piece) if move.color == piece.color => false
        case None => false
        case _ => true
    end captureMove

    def standardMove(): Boolean =
    // override def standardMove(): Boolean =
      board.getPieceAt(move.end) match
        case Some(piece) => false
        case None => true // Knights' paths don't need to be checked
    end standardMove
    
    false // Need something here
  end isValidMove
end Knight

object Knight extends HasStartingPosition:
  def apply(color: Color): Knight                    = new Knight(color)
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
