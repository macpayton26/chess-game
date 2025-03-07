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

////////////////////////////////////  
// TODO
// - access modifiers?
////////////////////////////////////

package edu.uic.cs474.spring25.homework2
package board

import pieces.Piece

object GridManager:
                  // List[rank [file]]
  opaque type Grid = List[List[Option[Piece]]]

  object Grid:
    def apply(): Grid =
      for i <- (1 to 8).toList
      yield List.fill(8)(None)

  extension (g: Grid)
    def withPieceAt(piece: Piece, position: Position): Grid =
      val (row, col) = position.toIndex
      g.updated(row, g(row).updated(col, Some(piece)))

    def withoutPieceAt(position: Position): Grid =
      val (row, col) = position.toIndex
      g.updated(row, g(row).updated(col, None))

    private[board] def mapRows[A](f: List[Option[Piece]] => A): List[A] = g.reverseMap(f)

    private[board] def getPieceAt(position: Position): Option[Piece] = 
      val (row, col) = position.toIndex
      g(row)(col)

    // Returns a list of tuples containing the board positions and the piece at that position (if it exists)
    /* def positions: List[(Position, Option[Piece])] =
      for
        (row, rowIndex) <- g.zipWithIndex
        (cell, colIndex) <- row.zipWithIndex
      yield (Position((colIndex + 'a').toChar, rowIndex + 1), cell)
    end positions */

  end extension
end GridManager
