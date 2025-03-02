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
package edu.uic.cs474.spring25.homework2.exceptions

/** It's a good idea to create custom exceptions for your application.
  */
sealed abstract class ChessException(
    message: String,
    cause: Throwable
) extends Exception(message, cause)

final case class InvalidPositionError(
    message: String = "Invalid position given.",
    cause: Throwable = null
) extends ChessException(message, cause)

final case class InvalidCaptureError(
    message: String = "There's no piece to capture at the specified target.",
    cause: Throwable = null
) extends ChessException(message, cause)

final case class InvalidMoveError(
  message: String = "The move you declared is invalid.",
  cause: Throwable = null
) extends ChessException(message, cause)

final case class InvalidPropertiesError(
  message: String = "The move declared invalid properties of the piece you're moving.",
  cause: Throwable = null
) extends ChessException(message, cause)

final case class KingMissingError(
  message: String = "The king is missing from the board.",
  cause: Throwable = null
) extends ChessException(message, cause)