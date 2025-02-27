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
import board.*
import pieces.*

object MoveParser:
  //((piece)(starting space)(move type)(ending space)(additional)) OR (castle)
    // piece = ([KQRBN])?
    // starting space = ([a-h])([1-8])
    // move type = (-|x)
    // ending space = ([a-h])([1-8])
    // additional
      // promotion = ([QRBN])?
      // en passant = ([e.p.])?
    // castling = (O-O|O-O-O)
  val inputPattern = """([KQBNR])?([a-h])([1-8])(-|x)([a-h])([1-8])((?:[QBNR])|(?:e\.p\.))?|0-0|0-0-0""".r

  /** Parse the input. Return either a move if the parse was successful, or None
    * if the move could not be parsed.
    *
    * Note that this method should not check the semantics of the move (leave
    * that to the board). Instead, this should just check that a move is
    * well-formed syntactically.
    *
    * You are free to implement this however you like. Some ideas:
    *   - Regular Expressions
    *   - A combinatorial parsing library for Scala (e.g.,
    *     scala-parser-combinators or uparse)
    */
  def parse(input: String, currentColor: Color): Option[Move] = 
    input match
      case inputPattern(piece, startFile, startRank, moveType, endFile, endRank, additional) =>
        val pieceType = piece match
          case "K" => King    // Error: this is attempting to create a new instance of the piece,
          case "Q" => Queen   // which is of type HasStatingPosition. I want to return the current
          case "B" => Bishop  // instance of the piece, not create a new one.
          case "N" => Knight
          case "R" => Rook
          case _ => Pawn
        val start = Position(startFile.head, startRank.toInt)
        val end = Position(endFile.head, endRank.toInt)
        val isCapture = moveType == "x"
        val isEnPassant = additional == "e.p."
        val promotion = additional match
          case "Q" => Some('Q')
          case "B" => Some('B')
          case "N" => Some('N')
          case "R" => Some('R')
          case _ => None
        Some(Move(start, end, currentColor, isCapture, false, isEnPassant, promotion = promotion))
      case "0-0" =>
        Some(Move(Position('e', 1), Position('g', 1), currentColor, false, true, false, None)) // declare a castleMove method? class?
      case "0-0-0" =>
        Some(Move(Position('e', 1), Position('c', 1), currentColor, false, true, false, None))
      case _ =>
        println(s"Invalid move format: $input")
        None
  end parse
end MoveParser

// basic game loop
trait Game:
  var board: Board // Mutable: the board will update every turn.
  var currentColor: Color = White // Mutabe: the color will alternate between White and Black

  def start(): Unit =
    while !board.isGameOver do
      println(board.show)
      println(s"Current turn: ${currentColor}")
      println(
        "Enter your move in long algebraic notation (or type 'resign' to quit):"
      )
      val input = scala.io.StdIn.readLine().trim
      if input.equalsIgnoreCase("resign") then
        println(s"${currentColor} resigns. Game over.")
        sys.exit(0)
      MoveParser.parse(input, currentColor) match
        case Some(move) =>
          board.makeMove(move) match
            case Left(b)   => this.board = b
            case Right(ex) => ???
          // switch turn after a valid move
          currentColor = if currentColor == White then Black else White
        case None => ???
      end match
    end while
    println("Game over.")
  end start
end Game

class ClassicGame extends Game:
  var board: Board = Board(isVariant = false)

class VariantGame extends Game:
  var board: Board = Board(isVariant = true)
