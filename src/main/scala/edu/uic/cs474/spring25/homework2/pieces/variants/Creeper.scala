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
  // EXPLODE AND TRANSFORM
  /////////////////////////////////////////////////

  def explode(board: Board, position: Position): Board = 
    val positionsToExplode = 
      (for
        dx <- -1 to 1
        dy <- -1 to 1

        newPos = try
          Some(position.shift(dx, dy))
        catch
          case ex: InvalidPositionError => None
        
        if newPos.exists(pos => board.getPieceAt(pos).exists(_.color != this.color))
      yield
          newPos).flatten
    

    val explodedBoard: Board = positionsToExplode.foldLeft(board) { (b, pos) =>
      board.getPieceAt(pos).foreach { piece =>
        piece.color.capturedList = piece.color.capturedList :+ piece
      }
      b.removePieceAt(pos)
    }

    explodedBoard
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