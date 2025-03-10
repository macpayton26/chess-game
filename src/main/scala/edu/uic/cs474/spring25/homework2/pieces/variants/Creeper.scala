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
package variants

import board.*
import edu.uic.cs474.spring25.homework2.exceptions.{InvalidPositionError}

class Creeper private (color: Color) extends King(color):
  override val baseSymbol: String = "C"

  override def isValidMove(move: Move, board: Board): Boolean = 
    // Moves the same as a regular King
    super.isValidMove(move, board)

  /////////////////////////////////////////////////
  // EXPLODE THEN TRANSFORM
  /////////////////////////////////////////////////

  def explode(board: Board, position: Position): Board = 
    val positionsToExplode = 
      for
        dx <- -1 to 1
        dy <- -1 to 1
      yield
        val newPos = try
          position.shift(dx, dy)
        catch
          case ex: InvalidPositionError => position // move on if newPos isn't valid
        if board.getPieceAt(newPos).exists(_.color != this.color) 
          then Some(newPos)
        else
          None
    
    /* var newBoard: Board =  */positionsToExplode.flatten.foldLeft(board) { (b, pos) =>
      color.capturedList = color.capturedList :+ b.getPieceAt(pos).get.asInstanceOf[Piece]
      b.removePieceAt(pos)
    }

    //newBoard = newBoard.removePieceAt(position).putPieceAt(King(color), position)

    //newBoard
  end explode

  def transform(): King = new King(color).asInstanceOf[King]
end Creeper

object Creeper extends HasStartingPosition:
  def apply(color: Color): Creeper =
    new Creeper(color)

  def getStartingPositions(color: Color): Position | Seq[Position] = 
    color match
      case White => Position('e', 1)
      case Black => Position('e', 8)