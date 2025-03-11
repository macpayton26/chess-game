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

////////////////////////////
// TODO
// - exception handling - what happens if the Board.makeMove() returns and exception?
// - game loop: what happens if the user enters an invalid move?
// - access modifiers
// - comments
////////////////////////////

package edu.uic.cs474.spring25.homework2
import board.*
//import pieces.Piece

object MoveParser:
  val inputPattern = """([KQBNRSC])?([a-h])([1-8])(-|x)([a-h])([1-8])((?:[QBNR])|(?:e\.p\.))?|0-0|0-0-0""".r
  var pieceType: String = ""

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
  def parse(input: String, currentColor: Color)(using board: Board)(using g: Game): Option[Move] = 
    input match
      case _ if input.toLowerCase() == "resign" => 
        println(s"$currentColor resigns.")
        board.isGameOver = true
        None
      case "0-0" =>
        currentColor match
          case White => Some(Move(Position('e', 1), Position('g', 1), currentColor, false, true, false, None))
          case Black => Some(Move(Position('e', 8), Position('g', 8), currentColor, false, true, false, None))
      case "0-0-0" =>
        currentColor match
          case White => Some(Move(Position('e', 1), Position('c', 1), currentColor, false, true, false, None))
          case Black => Some(Move(Position('e', 8), Position('c', 8), currentColor, false, true, false, None))
      case inputPattern(piece, startFile, startRank, moveType, endFile, endRank, additional) =>
        // Ensure the move was declared on the correct
        pieceType = piece match
          case null if g.isInstanceOf[VariantGame] => "#"
          case null if g.isInstanceOf[ClassicGame] => "p"
          case p if "KQBNRSC".contains(p) => piece
          case _ => null // throw an exception?
        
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

        board.getPieceAt(start) match
          case None =>
            println(s"No piece found at $start")
            None
          case Some(piece) =>
            if (pieceType != board.getPieceAt(start).get.baseSymbol) then
              // IllegalDeclarationError
              println(s"Invalid piece type declared in move: $pieceType; expecting ${board.getPieceAt(start).get.baseSymbol}")
              None
            else
              Some(Move(start, end, currentColor, isCapture, false, isEnPassant, promotion = promotion))
            end if
        end match
      case _ =>
        println(s"Invalid move format: $input")
        None
  end parse
end MoveParser

// basic game loop
trait Game: // Game.scala: 91 [3]
  var board: Board // Mutable: the board will update every turn.
  var currentColor: Color = White // Mutabe: the color will alternate between White and Black
  var turnNumber: Int = 1 // Mutable: the turn number will increment every turn
  var lastMove: Move = null // Mutable: the last move will be updated every turn

  def start(): Unit =
    while !board.isGameOver do
      println("--------------------\n")
      println(board.show)
      println("\n--------------------")
      // if captureList is not empty, print the captured pieces

      if Black.capturedList.nonEmpty then
        println(s"White captured: ${Black.capturedList.mkString(", ")}")
        println("--------------------")
      if White.capturedList.nonEmpty then
        println(s"Black captured: ${White.capturedList.mkString(", ")}")
        println("--------------------")

      
      if lastMove != null then
        println(s"\nLast move: ${board.getPieceAt(lastMove.end).get.symbol}${lastMove}")
      println(s"\nCurrent turn: $turnNumber | Next to move: ${currentColor}")
      println(
        "Enter your move in long algebraic notation (or type 'resign' to quit):"
      )
      val input = scala.io.StdIn.readLine().trim

      MoveParser.parse(input, currentColor)(using board)(using this) match
        case Some(move) =>
          board.makeMove(move) match // Game.scala:126 [2]
            case Left(b)   => 
              lastMove = move
              this.board = b
              turnNumber = if currentColor == Black then turnNumber + 1 else turnNumber // only increment after Black moves
              currentColor = if currentColor == White then Black else White
            case Right(ex) => 
              println(s"Invalid move: ${ex.getMessage}")
              println("Please try again.")
              println("--------------------")
        case None if input.toLowerCase() == "resign" => ()
        case None => 
          println("Invalid move format. Please try again.")
          println("--------------------")
      end match
    end while
    println("Game over.")
  end start
end Game

class ClassicGame extends Game:
  var board: Board = Board(isVariant = false)

class VariantGame extends Game: // Game.scala: 148 [4]
  var board: Board = Board(isVariant = true)
