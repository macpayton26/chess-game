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

//////////////////////////////////////
// TODO
// - access modifiers?
//////////////////////////////////////

package edu.uic.cs474.spring25.homework2.board

/** Encapsulates a starting and ending position, the color that is moving,
  * whether the move is a capture, and whether the move involves a promotion.
  * Note that isCastle is included to handle castling, which is actually two
  * moves in one. I suggest you encode the start and end position of the King in
  * a castle move, and then handle the rook according to the isCastle parameter.
  */
case class Move(
    start: Position,
    end: Position,
    color: Color,
    isCapture: Boolean,
    isCastle: Boolean = false,
    isEnPassant: Boolean = false,
    var promotion: Option[Char] = None
):

  def isPathClear(board: Board): Boolean =
    if start.file == end.file then // vertical movement
      val step = 
        if start.rank < end.rank then 1 // moving up
        else -1 // moving down

      val intermediatePositions = (start.rank + step until end.rank by step).map(
        rank => Position(start.file, rank)
      )
      intermediatePositions.forall(board.getPieceAt(_).isEmpty)
    
    else if start.rank == end.rank then // horizontal movement
      val step = 
        if start.file < end.file then 1 //moving right
        else -1 // moving left

      val intermediatePositions = (start.file + step until end.file by step).map(
        file => Position(file.toChar, start.rank)
      )
      intermediatePositions.forall(board.getPieceAt(_).isEmpty)

    else if Math.abs(end.file - start.file) == Math.abs(end.rank - start.rank) then // diagonal movement
      val fileStep = 
        if start.file < end.file then 1 // moving right 
        else -1 // moving left
      val rankStep = 
        if end.rank > start.rank then 1 // moving up 
        else -1 // moving down

      val intermediatePositions = (1 until Math.abs(end.file - start.file)).map(
        i => Position((start.file + i * fileStep).toChar, start.rank + i * rankStep)
      )
      intermediatePositions.forall(board.getPieceAt(_).isEmpty)

    else // non-linear movement, e.g. Knight 
      true
    end if   
  end isPathClear

  override def toString(): String = 
    if isCastle then 
      if this.end.file == 'g' then 
        "0-0" // kingside castling move
      else
        "0-0-0" // queenside castling
    else
      val captureString = if isCapture then "x" else "-"

      val additional = 
        if isEnPassant then "e.p."
        else promotion match
            case Some(promotion) => s"=$promotion"
            case None => ""
        end if

      s"${start.file}${start.rank}$captureString${end.file}${end.rank}$additional"
  end toString
end Move