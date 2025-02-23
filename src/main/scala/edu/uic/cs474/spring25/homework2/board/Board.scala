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
import pieces.*
import GridManager.*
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

      else
        val pieces = List(
          (Pawn, (color: Color) => Pawn(color)),
          (Rook, (color: Color) => Rook(color)),
          (Knight, (color: Color) => Knight(color)),
          (Bishop, (color: Color) => Bishop(color)),
          (Queen, (color: Color) => Queen(color)),
          (King, (color: Color) => King(color))
        )
        val colors = List(White, Black) // want black pieces to be on top of board

        colors.foldLeft(GridManager.Grid()) { (grid, color) =>
          pieces.foldLeft(grid) { (currentGrid, pieceTuple) =>
            val (pieceCompanion, createPiece) = pieceTuple
            pieceCompanion.getStartingPositions(color) match
              case positions: Seq[Position] =>
                positions.foldLeft(currentGrid) { (g, position) =>
                    g.withPieceAt(createPiece(color), position)
                }
              case position: Position =>
                currentGrid.withPieceAt(createPiece(color), position)
          }
        }

/*         val classicGridUpdated = 
          for (color <- colors)
            for (piece <- pieceConstructors)
              piece.getStartingPositions(color) match
                case positions: Seq[Position] =>
                  for (positions <- piece.getStartingPositions(color))
                    classicGrid.withPieceAt(piece, position)
                case position: Position =>
                  classicGrid.withPieceAt(piece, piece.getStartingPositions(color))
 */              
        //classicGrid()
    new Board(startingGrid)
  end apply

  /* Provides Board rendering (feel free to put the actual board printing logic
   * in a Show[Grid]) */
  given Show[Board]:
    def _show(b: Board): String = 
      val grid = b.grid
      
      val fileLabels = "   a  b  c  d  e  f  g  h"

      val boardWithRanks = grid.mapRows {
        row =>
          "[" + 
          row.map {
            case Some(piece) => piece.symbol
            case None => " "
          }.mkString("][")
          + "]"
      }.zipWithIndex.map {
        case (rowStr, i) => s"${8 - i} $rowStr"
      }.mkString("\n")

      s"$fileLabels\n$boardWithRanks"
end Board
