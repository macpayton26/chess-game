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

//import edu.uic.cs474.spring25.homework2.board.Board

@main // Main.scala: 17 [6]
def main(args: String*) =
   //val board = Board(isVariant = false)
    //println(board.show)
    println(
      "Welcome to Chess!\nSelect game mode: 'classic' for standard chess or 'variant' for Chess++ variant:"
    )
    val mode = scala.io.StdIn.readLine().trim.toLowerCase
    println(s"Mode selected: $mode")
    val game = mode match
      case "variant" => new VariantGame
      case _         => new ClassicGame
    println("Starting game...")
    game.start() // Main.scala: 30 [5]
    //val game = new ClassicGame
    //game.start()
end main
