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
import scala.util.Random

class ProbabilisticPawn private (color: Color) extends Pawn(color):
  override val baseSymbol: String = "#"
  
  override def isValidMove(move: Move, board: Board): Boolean = 
    // Moves the same as a regular pawn
    super.isValidMove(move, board)

  def transform(): Piece = 
    val rand = Random.nextDouble() * 100

    rand match
      case x if x < 85 => this // 85% chance of no change
      case x if x < 90 => new Pawn(color) // 5% chance of changing into regular pawn
      case x if x < 93 => new Knight(color) // 3% chance of changing into knight
      case x if x < 96 => new Bishop(color) // 3% chance of changing into bishop
      case x if x < 98 => new Rook(color) // 2% chance of changing into rook
      case _ => new Queen(color) // 2% chance of changing into queen
    

object ProbabilisticPawn extends HasStartingPosition:
  def apply(color: Color): ProbabilisticPawn =
    new ProbabilisticPawn(color)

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
end ProbabilisticPawn
