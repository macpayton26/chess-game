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

//////////////////////////
// TODO
// - handle Pawn.hasMoved
// - handle capture moves
// - handle castling moves
// - access modifers
// - check for checkmate after every move - if yes, then gameOver = true
// - comments
// - pawnPromotion
//////////////////////////

package edu.uic.cs474.spring25.homework2
package board

import exceptions.{ChessException, InvalidMoveError, KingMissingError}
import util.Show
import pieces.*
import GridManager.*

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
    val pieceOpt = getPieceAt(move.start)

    pieceOpt match
      case Some(piece) if piece.color == move.color && piece.isValidMove(move, this) =>
          val newBoard = updateBoard(move, piece)

          // Check if the move would put currentColor's king in check
          val currentColorKing = newBoard.pieces.find { 
            case (_, piece) => piece.isInstanceOf[King] && piece.color == move.color 
          }.map(_._2).getOrElse(throw KingMissingError(s"${move.color} king is missing"))
          val currentColorKingPosition = newBoard.pieces.find { 
            case (_, piece) => piece.isInstanceOf[King] && piece.color == move.color 
          }.map(_._1).getOrElse(throw KingMissingError(s"${move.color} king is missing"))
          if !currentColorKing.asInstanceOf[King].isInCheck(currentColorKingPosition, newBoard) then
            Left(newBoard)
          else
            Right(new InvalidMoveError("The move puts your king in check."))
      case  Some(_) => 
        Right(new InvalidMoveError("The move is invalid for the piece you're trying to move."))
      case None => 
        Right(new InvalidMoveError("There's no piece at the starting position."))
    end match
  end makeMove
  
  def updateBoard(move: Move, movingPiece: Piece): Board = 
    val newGrid = grid.withoutPieceAt(move.start).withPieceAt(movingPiece, move.end)
    new Board(newGrid)

  // Returns a map of positions on the board and, if there is a piece at that position, the piece.
  def pieces: Map[Position, Piece] = 
    (for {
      file <- 'a' to 'h'
      rank <- 1 to 8
      pieceOpt = grid.getPieceAt(Position(file, rank))
      piece <- pieceOpt
    } yield (Position(file, rank), piece)).toMap
  end pieces

  // Returns the piece at the given position
  def getPieceAt(position: Position): Option[Piece] =
    grid.getPieceAt(position)
  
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
        val colors = List(White, Black)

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
