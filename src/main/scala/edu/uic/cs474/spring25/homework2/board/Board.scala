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
package board

import exceptions.ChessException
import util.Show
import pieces.Piece
import edu.uic.cs474.spring25.homework2.exceptions.InvalidPositionError

// the Board class represents the game state (an 8x8 grid) and implements move execution and rendering
class Board private (
    private val grid: GridManager.Grid
):

  /** Tries to execute the given move.
    *
    * @param move
    *   The [[Move]] to try to execute.
    * @return
    *   The updated board if the [[Move]] was successful, otherwise an
    *   Exception.
    */
  def makeMove(move: Move): Either[Board, ChessException] =
    ???

  def getPieceAt(position: Position): Option[Piece] =
    if position.isValid then 
      grid.getPieceAt(position)
    else
      throw InvalidPositionError()
  
  /** May be useful if you want to render the board differently depending on
    * whether the game is over or not.
    */
  var isGameOver: Boolean = false

end Board

object Board:
  /** Creates a new game board with all the pieces in starting positions.
    *
    * @param isVariant
    *   Use Chess++ rules if true, otherwise just Chess.
    * @return
    *   A new Board.
    */
  def apply(isVariant: Boolean): Board =
    // Initialize the grid to a starting position.
    val startingGrid: GridManager.Grid =
      if isVariant then ???
      else ???
    new Board(startingGrid)
  end apply

  /* Provides Board rendering (feel free to put the actual board printing logic
   * in a Show[Grid]) */
  given Show[Board]:
    def _show(b: Board): String = ???
end Board
