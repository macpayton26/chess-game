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
// - access modifiers?
////////////////////////////

package edu.uic.cs474.spring25.homework2.board

import edu.uic.cs474.spring25.homework2.exceptions.InvalidPositionError

// represents a board square using a file (a–h) and rank (1–8), is immutable
case class Position private (file: Char, rank: Int):
  private[board] def toIndex: (Int, Int) = (rank - 1, file - 'a')
  
  def shift(column: Int, row: Int): Position =
    Position((file + column).toChar, rank + row)
  
  private def isValid: Boolean =
    file >= 'a' && file <= 'h' && rank >= 1 && rank <= 8
  
  override def equals(obj: Any): Boolean = obj match
    case position2: Position => file == position2.file && rank == position2.rank
    case _ => false
  end equals
end Position

object Position:
  def apply(file: Char, rank: Int): Position =
    val p = new Position(file, rank)
    if p.isValid then p
    else throw InvalidPositionError(s"Position ${rank}${file} is not valid.")
end Position
