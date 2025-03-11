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
// - access modifers
// - comments
//////////////////////////

package edu.uic.cs474.spring25.homework2
package board

import exceptions.{ChessException, InvalidMoveError, KingMissingError}
import util.Show
import pieces.*
import GridManager.*
import edu.uic.cs474.spring25.homework2.pieces.variants.ProbabilisticPawn
import edu.uic.cs474.spring25.homework2.pieces.variants.SuperBishop
import edu.uic.cs474.spring25.homework2.pieces.variants.Creeper

// the Board class represents the game state (an 8x8 grid) and implements move execution and rendering
class Board private (
    private val grid: GridManager.Grid,
    val isVariant: Boolean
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
    val pieceOpt = getPieceAt(move.start) // Board.scala: 45

    // re: isValidMove exception handling:
    // break isValidMove into a try/catch block
    // if caught, right(ex)

    pieceOpt match
      case Some(piece) if piece.color == move.color && piece.isValidMove(move, this) => 
          val newBoard = 
            if piece.isInstanceOf[Creeper] && move.isCapture then
              val creeperToKing = piece.asInstanceOf[Creeper].transform()
              val explodedBoard = updateBoard(move, creeperToKing)
              piece.asInstanceOf[Creeper].explode(explodedBoard, move.end)
            else
              updateBoard(move, piece)

          val capturedPiece = 
            if move.isCapture  && !move.isEnPassant then
              this.getPieceAt(move.end) match
                case Some(piece) => piece
                case None => throw new InvalidMoveError("Invalid capture move")

            else if move.isCapture && move.isEnPassant then
              move.color match
                case White => this.getPieceAt(move.end.shift(0, -1)) match
                  case Some(piece) => piece
                  case None => throw new InvalidMoveError("Invalid capture move")
                case Black => this.getPieceAt(move.end.shift(0, 1)) match
                  case Some(piece) => piece
                  case None => throw new InvalidMoveError("Invalid capture move")
            else
              None

          // Check if the move would put currentColor's king in check
          val currentColorKing = newBoard.pieces.find { 
            case (_, piece) => piece.isInstanceOf[King] && piece.color == move.color 
          }.map(_._2).getOrElse(throw KingMissingError(s"${move.color} king is missing"
          )).asInstanceOf[King]

          if !currentColorKing.isInCheck(newBoard) then 
            // If the currentColorKing is not in check, then it's a valid move
            // The piece is a pawn, increment moveCount by 1
            if piece.isInstanceOf[Pawn] then
              piece.asInstanceOf[Pawn].moveCount += 1

            // If a capture move, add the captured piece to currentColor's captureList
            val opponentColor = if move.color == White then Black else White
            if move.isCapture then
              opponentColor.capturedList = opponentColor.capturedList :+ capturedPiece.asInstanceOf[Piece]

            // If the move results in a checkmate, set isGameOver to true
            val opponentKing = newBoard.pieces.find { 
              case (_, piece) => piece.isInstanceOf[King] && piece.color == opponentColor 
            }.map(_._2).getOrElse(throw KingMissingError(s"${opponentColor} king is missing")
            ).asInstanceOf[King]
 
            if opponentKing.isInCheckmate(newBoard) then // Board.scala: 95
              println(s"${move.color} wins!")
              newBoard.isGameOver = true
            else if(opponentKing.isInCheck(newBoard)) then
              println(s"${move.color} puts ${opponentColor} in check!")

            if piece.isInstanceOf[ProbabilisticPawn] then 
              val newPiece = piece.asInstanceOf[ProbabilisticPawn].transform()
              val probPawnBoard = updateBoard(move, newPiece)
              Left(probPawnBoard)
            else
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
    var newGrid = grid.withoutPieceAt(move.start) // Mutable: building iteratively - lots of branches

    // If the move is a capture move, remove the captured piece
    if move.isCapture && move.isEnPassant then
      move.color match
        case White => newGrid.withoutPieceAt(move.end.shift(0, -1))
        case Black => newGrid.withoutPieceAt(move.end.shift(0, 1))
    else if move.isCapture then
      newGrid = newGrid.withoutPieceAt(move.end)
    
    newGrid = newGrid.withPieceAt(movingPiece, move.end)
    // If the move is a pawn promotion, replace the pawn with the promoted piece
    if move.promotion.isDefined then
      val promotedPiece = move.promotion.get match
        case 'Q' => Queen(movingPiece.color)
        case 'R' => Rook(movingPiece.color)
        case 'B' => Bishop(movingPiece.color)
        case 'N' => Knight(movingPiece.color)
        case _   => throw new InvalidMoveError("Invalid promotion piece declared.")
      newGrid = newGrid.withoutPieceAt(move.end).withPieceAt(promotedPiece, move.end)

    // If the move is a castling move, move the rook to the appropriate position
    if move.isCastle then
      move.end.file match
        case 'g' => // Kingside castling 
          newGrid = newGrid.withoutPieceAt(Position('h', move.end.rank)).withPieceAt(Rook(movingPiece.color), Position('f', move.end.rank))
        case 'c' => // Queenside castling
          newGrid = newGrid.withoutPieceAt(Position('a', move.end.rank)).withPieceAt(Rook(movingPiece.color), Position('d', move.end.rank))

    new Board(newGrid, this.isVariant)
  end updateBoard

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

  // Places a piece at a given position; exposes grid.withPieceAt()
  def putPieceAt(piece: Piece, position: Position): Board = 
    val newBoard: Board =
      if grid.getPieceAt(position).isDefined then 
        new Board(grid.withoutPieceAt(position).withPieceAt(piece, position), this.isVariant)
      else
        new Board(grid.withPieceAt(piece, position), this.isVariant)

    newBoard
  end putPieceAt

  // Removes a piece at a given position; exposes grid.withoutPieceAt
  def removePieceAt(position: Position): Board = 
    val newBoard: Board = 
      if grid.getPieceAt(position).isDefined then
        new Board(grid.withoutPieceAt(position), this.isVariant)
      else
        this

    newBoard
  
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
      if isVariant then 
        val pieces = List(
          (ProbabilisticPawn, (color: Color) => ProbabilisticPawn(color)),
          (Rook, (color: Color) => Rook(color)),
          (Knight, (color: Color) => Knight(color)),
          (SuperBishop, (color: Color) => SuperBishop(color)),
          (Queen, (color: Color) => Queen(color)),
          (Creeper, (color: Color) => Creeper(color))
        )
        val colors = List(White, Black)

        colors.foldLeft(GridManager.Grid()) ( (grid, color) =>
          pieces.foldLeft(grid) { (currentGrid, pieceTuple) =>
            val (pieceCompanion, createPiece) = pieceTuple
            pieceCompanion.getStartingPositions(color) match
              case positions: Seq[_] if positions.forall(_.isInstanceOf[Position]) =>
                positions.asInstanceOf[Seq[Position]].foldLeft(currentGrid) { (g, position) =>
                    g.withPieceAt(createPiece(color), position)
                }
              case position: Position =>
                currentGrid.withPieceAt(createPiece(color), position)
              case _ => currentGrid // if there's an error, just return the current grid
          }
        )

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

        colors.foldLeft(GridManager.Grid()) ( (grid, color) =>
          pieces.foldLeft(grid) { (currentGrid, pieceTuple) =>
            val (pieceCompanion, createPiece) = pieceTuple
            pieceCompanion.getStartingPositions(color) match
              case positions: Seq[_] if positions.forall(_.isInstanceOf[Position]) =>
                positions.asInstanceOf[Seq[Position]].foldLeft(currentGrid) { (g, position) =>
                    g.withPieceAt(createPiece(color), position)
                }
              case position: Position =>
                currentGrid.withPieceAt(createPiece(color), position)
              case _ => currentGrid // if there's an error, just return the current grid
          }
        )
    new Board(startingGrid, isVariant)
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
