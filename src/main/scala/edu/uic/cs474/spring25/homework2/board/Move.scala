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
    promotion: Option[Char] = None
)
