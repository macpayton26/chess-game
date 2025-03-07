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

import edu.uic.cs474.spring25.homework2.pieces.Piece

///////////////////////////
// TODO
// - Color.equals()
// - access modifiers?
///////////////////////////

// colors for the pieces
sealed trait Color:
  var capturedList: List[Piece] = List() // var: will be updated over the course of the game
  override final def equals(obj: Any): Boolean = obj match
    case color2: Color => this.getClass == color2.getClass
    case _ => false
  end equals

case object White extends Color
case object Black extends Color
