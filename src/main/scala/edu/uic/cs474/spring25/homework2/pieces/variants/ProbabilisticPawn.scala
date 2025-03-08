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

class ProbabilisticPawn private (color: Color) extends Pawn(color):
  override val baseSymbol: String = "#"
  override def symbol: String                                 = ???
  override def isValidMove(move: Move, board: Board): Boolean = ???

object ProbabilisticPawn extends HasStartingPosition:
  def apply(color: Color): ProbabilisticPawn =
    new ProbabilisticPawn(color)

  def getStartingPositions(color: Color): Position | Seq[Position] = ???
end ProbabilisticPawn
