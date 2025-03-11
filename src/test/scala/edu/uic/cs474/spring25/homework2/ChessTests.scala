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
package testing

import edu.uic.cs474.spring25.homework2.board.{Color, Black, White, Position, Board, Move}
import edu.uic.cs474.spring25.homework2.exceptions.{InvalidPositionError, InvalidMoveError, ChessException}
import edu.uic.cs474.spring25.homework2.pieces.*
import munit.FunSuite
import edu.uic.cs474.spring25.homework2.pieces.variants.*

/** Hint: For many of these tests, it will likely be helpful to define a quick
  * way to set up a board a certain way, in order to test that different moves
  * and captures work as intended.
  */
class ChessTests extends FunSuite:
  /////////////////////////////////
  // Initialization Tests
  /////////////////////////////////
  // Test 1: Positions initialize correctly
  test("Position validation"):
    Position('a', 1)
    intercept[InvalidPositionError](Position('i', 1))
    intercept[InvalidPositionError](Position('a', 0))



  // Test 2: Board initializes correctly
  test("Board is correctly initialized at the start of a game"):
    val board = Board(false)

    val expectedPositions = Map(
      Position('a', 8) -> Rook(Black), Position('d', 8) -> Queen(Black), Position('g', 8) -> Knight(Black),
      Position('b', 7) -> Pawn(Black), Position('e', 7) -> Pawn(Black), Position('h', 7) -> Pawn(Black),
      Position('c', 2) -> Pawn(White), Position('f', 2) -> Pawn(White),
      Position('c', 1) -> Bishop(White), Position('e', 1) -> King(White), Position('h', 1) -> Rook(White)
    )

    for ((position, piece) <- expectedPositions) {
      assertEquals(board.getPieceAt(position), Some(piece))
    }

    // Check that all other positions are empty
    for (file <- 'a' to 'h'; rank <- 3 to 6) {
      assertEquals(board.getPieceAt(Position(file, rank)), None)
    }



  // Test 3: The board is rendered properly
  test("The board is rendered properly."):
    // Copied from Piece.scala; I tried to reference them in Strings below,
    // ex: ${Piece.whiteBackground}, but I was getting an error.
    val whiteBackground = "\u001b[47m"
    val blackText = "\u001b[30m"
    val reset = "\u001b[0m"

    // Make white pieces more readable
    val p: String = s"${whiteBackground}${blackText}p${reset}"
    val R: String = s"${whiteBackground}${blackText}R${reset}"
    val N: String = s"${whiteBackground}${blackText}N${reset}"
    val B: String = s"${whiteBackground}${blackText}B${reset}"
    val Q: String = s"${whiteBackground}${blackText}Q${reset}"
    val K: String = s"${whiteBackground}${blackText}K${reset}"
    val o: String = s"${whiteBackground}${blackText}#${reset}" // can't use # as a variable name
    val S: String = s"${whiteBackground}${blackText}S${reset}"
    val C: String = s"${whiteBackground}${blackText}C${reset}"

    val classicBoard = Board(false)
    val classicBoardObtained: String = classicBoard.show
    val classicBoardExpected: String = "   a  b  c  d  e  f  g  h\n" +
                                       "8 [R][N][B][Q][K][B][N][R]\n" + 
                                       "7 [p][p][p][p][p][p][p][p]\n" +
                                       "6 [ ][ ][ ][ ][ ][ ][ ][ ]\n" + 
                                       "5 [ ][ ][ ][ ][ ][ ][ ][ ]\n" +
                                       "4 [ ][ ][ ][ ][ ][ ][ ][ ]\n" + 
                                       "3 [ ][ ][ ][ ][ ][ ][ ][ ]\n" +
                                      s"2 [$p][$p][$p][$p][$p][$p][$p][$p]\n" + 
                                      s"1 [$R][$N][$B][$Q][$K][$B][$N][$R]"
    assertEquals(classicBoardObtained, classicBoardExpected)

    val variantBoard = Board(true)
    val variantBoardObtained: String = variantBoard.show
    val variantBoardExpected: String = "   a  b  c  d  e  f  g  h\n" +
                               "8 [R][N][S][Q][C][S][N][R]\n" + 
                               "7 [#][#][#][#][#][#][#][#]\n" +
                               "6 [ ][ ][ ][ ][ ][ ][ ][ ]\n" + 
                               "5 [ ][ ][ ][ ][ ][ ][ ][ ]\n" +
                               "4 [ ][ ][ ][ ][ ][ ][ ][ ]\n" + 
                               "3 [ ][ ][ ][ ][ ][ ][ ][ ]\n" +
                              s"2 [$o][$o][$o][$o][$o][$o][$o][$o]\n" + 
                              s"1 [$R][$N][$S][$Q][$C][$S][$N][$R]"
    assertEquals(variantBoardObtained, variantBoardExpected)



  //////////////////////////
  // Parsing Tests
  //////////////////////////
  // Implicit board will be used throughout the rest of the tests
  given board: Board = Board(false)
  given ClassicGame = new ClassicGame

  // Test 4: Parsing standard moves
  test("Parsing standard moves works."):
    // Testing a valid move declaration
    val moveOpt = MoveParser.parse("e2-e4", White)(using board)
    assert(moveOpt.isDefined, "MoveParser.parse() should return an Option[Move].")
    val move = moveOpt.get
    assertEquals(move.start, Position('e', 2), "Input: 'e2-e4' | .parse should set Move.start = Position('e', 2).")
    assertEquals(move.end, Position('e', 4), "Input: 'e2-e4' | .parse should set Move.end to Position('e', 4).")
    assert(!move.isCapture, "Standard moves should not be capture moves.")

    // Testing a mismatch piece input
    val invalidMoveOpt1 = MoveParser.parse("Bg2-h3", White)(using board) // Expecting to find a pawn at g2
    assert(!invalidMoveOpt1.isDefined, ".parse should return 'None' when the declared piece doesn't match the piece at Move.start.")

    // Testing no piece at Move.start
    val invalidMoveOpt2 = MoveParser.parse("Nc6-b8", Black)(using board) // Nothing currently at c6
    assert(!invalidMoveOpt2.isDefined, ".parse should return 'None' when there's no piece at Move.start.")

    // Testing invalid input
    val invalidMoveOpt3 = MoveParser.parse("Move pawn from H2 to H3", White)(using board)
    assert(!invalidMoveOpt3.isDefined, ".parse should return 'None' when moves are not declared in long algebraic notation.")



  // Test 5: Parsing capture moves
  test("Parsing capture moves works."):
    // Puts an annoynymous board into scope with a black bishop at h3 and a white queen at f5.
    given Board = board.putPieceAt(Bishop(Black), Position('h', 3)).putPieceAt(Queen(White), Position('f', 5))

    // Tests a valid capture move declaration
    val moveOpt = MoveParser.parse("Bh3xf5", Black)
    assert(moveOpt.isDefined, "If the input is valid, it should return a Move.")
    val move = moveOpt.get
    assertEquals(move.start, Position('h', 3), "Input: Bh3xf5 | Move.start should be Position('h', 3).")
    assertEquals(move.end, Position('f', 5), "Input: Bh3xf5 | Move.end should be Position('f', 5).")
    assert(move.isCapture, "This should set Move.isCapture to true.")

    // Testing a mismatch piece input
    val invalidMoveOpt1 = MoveParser.parse("Qh3xf5", Black) // Expecting to find a Bishop at h3
    assert(!invalidMoveOpt1.isDefined, ".parse should return 'None' when the declared piece doesn't match the piece at Move.start.")

    // Testing no piece at Move.start
    val invalidMoveOpt2 = MoveParser.parse("Nc6xb8", Black) // Nothing currently at c6
    assert(!invalidMoveOpt2.isDefined, ".parse should return 'None' when there's no piece at Move.start.")

    // Testing invalid input
    val invalidMoveOpt3 = MoveParser.parse("Move Bishop from h3 to capture Queen at f5", White)
    assert(!invalidMoveOpt3.isDefined, ".parse should return 'None' when moves are not declared in long algebraic notation.")



  // Test 6: Parsing castling moves
  test("Parsing castling works."):
    // Test kingside castling for White
    val kingsideCastleWhiteOpt = MoveParser.parse("0-0", White)(using board)
    assert(kingsideCastleWhiteOpt.isDefined)
    val kingsideCastleWhite = kingsideCastleWhiteOpt.get
    assertEquals(kingsideCastleWhite.start, Position('e', 1))
    assertEquals(kingsideCastleWhite.end, Position('g', 1))
    assert(kingsideCastleWhite.isCastle)
    
    // Test queenside castling for Black
    val queensideCastleBlackOpt = MoveParser.parse("0-0-0", Black)(using board)
    assert(queensideCastleBlackOpt.isDefined)
    val queensideCastleBlack = queensideCastleBlackOpt.get
    assertEquals(queensideCastleBlack.start, Position('e', 8))
    assertEquals(queensideCastleBlack.end, Position('c', 8))
    assert(queensideCastleBlack.isCastle)

    // Test invalid input
    val castleInvalidInputOpt = MoveParser.parse("Queenside castle white", White)(using board)
    assert(!castleInvalidInputOpt.isDefined)



  // Test 7: Testing en passant parsing
  test("Parsing en passant works"):
    // Puts an annoynymous board into scope with a white pawn at e5 and a black pawn at f5.
    val whitePawn1 = Pawn(White)
    val blackPawn1 = Pawn(Black)
    blackPawn1.moveCount = 1 // A piece being caught en passant would need to have just moved
    given epBoard1: Board = board.putPieceAt(whitePawn1, Position('e', 5)).putPieceAt(blackPawn1, Position('f', 5))

    // Test white en passant move
    val enPassantWhiteOpt = MoveParser.parse("e5xf6e.p.", White)(using epBoard1)
    assert(enPassantWhiteOpt.isDefined)
    val enPassantWhite = enPassantWhiteOpt.get
    assertEquals(enPassantWhite.start, Position('e', 5))
    assertEquals(enPassantWhite.end, Position('f', 6))
    assert(enPassantWhite.isCapture)
    assert(enPassantWhite.isEnPassant)

    // Put a black pawn on the board 
    val blackPawn2 = Pawn(Black)
    val whitePawn2 = Pawn(White)
    whitePawn2.moveCount = 1
    given epBoard2: Board = board.putPieceAt(blackPawn2, Position('a', 4)).putPieceAt(whitePawn2, Position('b', 4))

    // Test black en passant move
    val enPassantBlackOpt = MoveParser.parse("a4xb3e.p.", Black)(using epBoard2)
    assert(enPassantBlackOpt.isDefined)
    val enPassantBlack = enPassantBlackOpt.get
    assertEquals(enPassantBlack.start, Position('a', 4))
    assertEquals(enPassantBlack.end, Position('b', 3))
    assert(enPassantBlack.isCapture)
    assert(enPassantBlack.isEnPassant)

    val whitePawn3 = Pawn(White)    
    given epBoard3: Board = board.putPieceAt(whitePawn3, Position('d', 5))

    // Testing a mismatch piece input
    val invalidMoveOpt1 = MoveParser.parse("Rd5xc6e.p.", White)(using epBoard3)
    assert(!invalidMoveOpt1.isDefined)

    // Testing no piece at Move.start
    val invalidMoveOpt2 = MoveParser.parse("b5xc6e.p.", White)(using epBoard3)
    assert(!invalidMoveOpt2.isDefined)

    // Testing invalid input
    val invalidMoveOpt3 = MoveParser.parse("Capture Black's pawn at c5 en passant with the White pawn at d5", White)(using epBoard3)
    assert(!invalidMoveOpt3.isDefined)



  // Test 8: Parsing promotion moves
  test("Parsing promotions works"):
    val promotionPawnWhite = Pawn(White)
    val promotionPawnBlack = Pawn(Black)

    // Test no promotion - should still parse just fine, even if it doesn't follow logic
    given promotionBoard1: Board = board.putPieceAt(promotionPawnWhite, Position('e', 7))
    val noPromotionOpt = MoveParser.parse("e7-e8", White)(using promotionBoard1)
    assert(noPromotionOpt.isDefined)
    val noPromotion = noPromotionOpt.get
    assertEquals(noPromotion.start, Position('e', 7))
    assertEquals(noPromotion.end, Position('e', 8))
    assert(noPromotion.promotion.isEmpty)

    // Test white promotion to queen
    given promotionBoard2: Board = board.putPieceAt(promotionPawnWhite, Position('a', 7))
    val whitePromotionQueenOpt = MoveParser.parse("a7xb8Q", White)(using promotionBoard2)
    assert(whitePromotionQueenOpt.isDefined)
    val whitePromotionQueen = whitePromotionQueenOpt.get
    assertEquals(whitePromotionQueen.start, Position('a', 7))
    assertEquals(whitePromotionQueen.end, Position('b', 8))
    assert(whitePromotionQueen.promotion.contains('Q'))

    // Test black promotion to knight
    given promotionBoard3: Board = board.putPieceAt(promotionPawnBlack, Position('h', 2))
    val blackPromotionKnightOpt = MoveParser.parse("h2-h1N", Black)(using promotionBoard3)
    assert(blackPromotionKnightOpt.isDefined)
    val blackPromotionKnight = blackPromotionKnightOpt.get
    assertEquals(blackPromotionKnight.start, Position('h', 2))
    assertEquals(blackPromotionKnight.end, Position('h', 1))
    assert(blackPromotionKnight.promotion.contains('N'))




  /////////////////////////////////////
  // PAWN MOVEMENT TESTS
  /////////////////////////////////////
  // Test 9: Pawn first-turn move
  test("Pawns may move one or two spaces forward from their starting spaces."):
    // Test white pawn first move
    val whitePawnOpt = board.getPieceAt(Position('e', 2))
    assert(whitePawnOpt.isDefined)
    assert(whitePawnOpt.get.isInstanceOf[Pawn])

    val whitePawn = whitePawnOpt.get.asInstanceOf[Pawn]
    assert(whitePawn.moveCount == 0)

    val whitePawnMove1 = Move(Position('e', 2), Position('e', 3), White, isCapture = false)
    assert(whitePawn.isValidMove(whitePawnMove1, board),
           "Pawns may move one space forward from their starting position.")

    val whitePawnMove2 = Move(Position('e', 2), Position('e', 4), White, isCapture = false)
    assert(whitePawn.isValidMove(whitePawnMove2, board),
           "Pawns may move two spaces forward from their starting position.")

    val whitePawnMove3 = Move(Position('e', 2), Position('e', 5), White, isCapture = false)
    assert(!whitePawn.isValidMove(whitePawnMove3, board),
           "Pawns may not move more than two spaces forward from their starting position.")
    
    // Test black pawn first move
    val blackPawnOpt = board.getPieceAt(Position('e', 7))
    assert(blackPawnOpt.isDefined)
    assert(blackPawnOpt.get.isInstanceOf[Pawn])

    val blackPawn = blackPawnOpt.get.asInstanceOf[Pawn]
    assert(blackPawn.moveCount == 0)

    val blackPawnMove1 = Move(Position('e', 7), Position('e', 6), Black, isCapture = false)
    assert(blackPawn.isValidMove(blackPawnMove1, board),
           "Pawns may move one space forward from their starting position.")

    val blackPawnMove2 = Move(Position('e', 7), Position('e', 5), Black, isCapture = false)
    assert(whitePawn.isValidMove(blackPawnMove2, board),
           "Pawns may move two spaces forward from their starting position.")

    val blackPawnMove3 = Move(Position('e', 7), Position('e', 4), Black, isCapture = false)    
    assert(!whitePawn.isValidMove(blackPawnMove3, board),
           "Pawns may not move more than two spaces forward from their starting position.")



  // Test 10: Pawn movement after first move
  test("Pawns may only move one space foward after they have made a move."):
    // Create a board where each player has moved one pawn
    val whitePawnTurn1 = Move(Position('a', 2), Position('a', 3), White, isCapture = false)
    val blackPawnTurn1 = Move(Position('g', 7), Position('g', 5), Black, isCapture = false)

    var newBoard: Board = board
    newBoard.makeMove(whitePawnTurn1) match
      case Left(b) => newBoard = b
      case Right(ex) => newBoard
    newBoard.makeMove(blackPawnTurn1) match
      case Left(b) => newBoard = b
      case Right(value) => newBoard

    // Test White pawn moving after it's moved at least once
    val whitePawnOpt = newBoard.getPieceAt(Position('a', 3))
    assert(whitePawnOpt.isDefined)
    assert(whitePawnOpt.get.isInstanceOf[Pawn])

    val whitePawn = whitePawnOpt.get.asInstanceOf[Pawn]
    assert(whitePawn.moveCount == 1)

    val whitePawnTurn2_1 = Move(Position('a', 3), Position('a', 4), White, isCapture = false)
    assert(whitePawn.isValidMove(whitePawnTurn2_1, newBoard),
           "Pawns may move one space forward after they've moved from their starting position.")

    val whitePawnTurn2_2 = Move(Position('a', 3), Position('a', 5), White, isCapture = false)
    assert(!whitePawn.isValidMove(whitePawnTurn2_2, newBoard),
           "Pawns may not move more than one space after they're already moved once.")

    // Test Black pawn moving after it's moved at least once
    val blackPawnOpt = newBoard.getPieceAt(Position('g', 5))
    assert(blackPawnOpt.isDefined)
    assert(blackPawnOpt.get.isInstanceOf[Pawn])

    val blackPawn = blackPawnOpt.get.asInstanceOf[Pawn]
    assert(blackPawn.moveCount == 1)

    val blackPawnTurn2_1 = Move(Position('g', 5), Position('g', 4), Black, isCapture = false)
    assert(blackPawn.isValidMove(blackPawnTurn2_1, newBoard),
           "Pawns may move one space forward after they've moved from their starting position.")

    val blackPawnTurn2_2 = Move(Position('g', 5), Position('g', 3), Black, isCapture = false)
    assert(!blackPawn.isValidMove(blackPawnTurn2_2, newBoard),
           "Pawns may not move more than one space after they're already moved once.")



  // Test 11: Pawns capturing diagonally  
  test("Pawns may capture diagonally."):
    // Pieces to be captured
    val captureWhitePiece = Bishop(White)
    val captureBlackPiece = Rook(Black)

    // Put a board in scope
    given captureBoard: Board = board.putPieceAt(captureWhitePiece, Position('b', 6)).putPieceAt(captureBlackPiece, Position('g', 3))

    // Test white pawn capturing Rook@g3
    val whitePawnOpt1 = captureBoard.getPieceAt(Position('h', 2))
    assert(whitePawnOpt1.isDefined)
    assert(whitePawnOpt1.get.isInstanceOf[Pawn])
    val whitePawn1 = whitePawnOpt1.get.asInstanceOf[Pawn]
    val whitePawnCapture1 = Move(Position('h', 2), Position('g', 3), White, isCapture = true)

    val whitePawnOpt2 = captureBoard.getPieceAt(Position('f', 2))
    assert(whitePawnOpt2.isDefined)
    assert(whitePawnOpt2.get.isInstanceOf[Pawn])
    val whitePawn2 = whitePawnOpt2.get.asInstanceOf[Pawn]
    val whitePawnCapture2 = Move(Position('f', 2), Position('g', 3), White, isCapture = true)

    // Test black pawn capturing Bishop@b6
    val blackPawnOpt1 = captureBoard.getPieceAt(Position('a', 7))
    assert(blackPawnOpt1.isDefined)
    assert(blackPawnOpt1.get.isInstanceOf[Pawn])
    val blackPawn1 = blackPawnOpt1.get.asInstanceOf[Pawn]
    val blackPawnCapture1 = Move(Position('a', 7), Position('b', 6), Black, isCapture = true)

    val blackPawnOpt2 = captureBoard.getPieceAt(Position('c', 7))
    assert(blackPawnOpt2.isDefined)
    assert(blackPawnOpt2.get.isInstanceOf[Pawn])
    val blackPawn2 = blackPawnOpt2.get.asInstanceOf[Pawn]
    val blackPawnCapture2 = Move(Position('c', 7), Position('b', 6), Black, isCapture = true)

    assert(whitePawn1.isValidMove(whitePawnCapture1, captureBoard))
    assert(whitePawn2.isValidMove(whitePawnCapture2, captureBoard))
    assert(blackPawn1.isValidMove(blackPawnCapture1, captureBoard))
    assert(blackPawn2.isValidMove(blackPawnCapture2, captureBoard))



  // Test 12: Pawns ONLY capturing diagonally
  test("Pawns may *only* capture diagonally."):
    val whitePawn = Pawn(White)
    val blackPawn = Pawn(Black)

    given pawnForwardCaptureBoard: Board = board.putPieceAt(whitePawn, Position('c', 4))
        .putPieceAt(blackPawn, Position('c', 5))

    val whiteForwardCapture = Move(Position('c', 4), Position('c', 5), White, isCapture = true)
    val blackForwardCapture = Move(Position('c', 5), Position('c', 4), Black, isCapture = true)

    assert(!whitePawn.isValidMove(whiteForwardCapture, pawnForwardCaptureBoard))
    assert(!blackPawn.isValidMove(blackForwardCapture, pawnForwardCaptureBoard))




  //////////////////////////////////    
  // Knight Movement Tests
  //////////////////////////////////
  // Test 13: Knights move in the 'L' shape
  test("Knights move as expected."):
    val whiteKnightOpt: Option[Piece] = board.getPieceAt(Position('g', 1))
    assert(whiteKnightOpt.isDefined)
    assert(whiteKnightOpt.get.isInstanceOf[Knight])
    val whiteKnight: Knight = whiteKnightOpt.get.asInstanceOf[Knight]
    val whiteKnightVertMove: Move = Move(Position('g', 1), Position('h', 3), White, isCapture = false)
    val whiteKnightHorMove: Move = Move(Position('h', 3), Position('f', 4), White, isCapture = false)
    val whiteKnightInvalidMove: Move = Move(Position('f', 4), Position('h', 6), White, isCapture = false)

    val blackKnightOpt: Option[Piece] = board.getPieceAt(Position('b', 8))
    assert(blackKnightOpt.isDefined)
    assert(blackKnightOpt.get.isInstanceOf[Knight])
    val blackKnight: Knight = blackKnightOpt.get.asInstanceOf[Knight]
    val blackKnightVertMove: Move = Move(Position('b', 8), Position('c', 6), Black, isCapture = false)
    val blackKnightHorMove: Move = Move(Position('c', 6), Position('e', 5), Black, isCapture = false)
    val blackKnightInvalidMove: Move = Move(Position('e', 5), Position('a', 5), Black, isCapture = false)

    var knightMoveBoard: Board = board // Mutable: changing after moves
    assert(whiteKnight.isValidMove(whiteKnightVertMove, knightMoveBoard))
    assert(blackKnight.isValidMove(blackKnightVertMove, knightMoveBoard))

    // Update board with VertMoves
    board.makeMove(whiteKnightVertMove) match
      case Left(b) => knightMoveBoard = b
      case Right(ex) => knightMoveBoard // do nothing
    board.makeMove(blackKnightVertMove) match
      case Left(b) => knightMoveBoard = b
      case Right(ex) => knightMoveBoard // do nothing
         
    assert(whiteKnight.isValidMove(whiteKnightHorMove, knightMoveBoard))
    assert(blackKnight.isValidMove(blackKnightHorMove, knightMoveBoard))

    assert(!whiteKnight.isValidMove(whiteKnightInvalidMove, knightMoveBoard))
    assert(!blackKnight.isValidMove(blackKnightInvalidMove, knightMoveBoard))



  // Test 14: Knights aren't blocked by pieces.
  test("Knights can jump over pieces."):
    val knightJumpBoard = board.putPieceAt(Pawn(Black), Position('b', 3))

    // Only testing a white knight: knights of both colors follow the same logic

    // White pieces:
      // Knight @ b1
      // Pawn 1 @ b2
      // Pawn 2 @ b3 (manually placed)
      // Bishop @ c1
      // Pawn 3 @ c2
    // Asserting that all of these pieces are present (or that something is there)
    // in order to demonstrate that all of the spaces passed over by the knight
    // to get to its destination are occupied. 
    val knightOpt: Option[Piece] = knightJumpBoard.getPieceAt(Position('b', 1))
    assert(knightOpt.isDefined)
    assert(knightOpt.get.isInstanceOf[Knight])
    val knight: Knight = knightOpt.get.asInstanceOf[Knight]
    val knightJumpMove: Move = Move(Position('b', 1), Position('c', 3), White, isCapture = false)

    // Direction of movement: ↑↑→
    val pawn1Opt: Option[Piece] = knightJumpBoard.getPieceAt(Position('b', 2))
    assert(pawn1Opt.isDefined)
    val pawn2Opt: Option[Piece] = knightJumpBoard.getPieceAt(Position('b', 3))
    assert(pawn2Opt.isDefined)

    // Direction of movement: →↑↑
    val bishopOpt: Option[Piece] = knightJumpBoard.getPieceAt(Position('c', 1))
    assert(bishopOpt.isDefined)
    val pawn3Opt: Option[Piece] = knightJumpBoard.getPieceAt(Position('c', 2))
    assert (pawn3Opt.isDefined)

    assert(knight.isValidMove(knightJumpMove, knightJumpBoard))



  // Test 15: Other pieces aren't able to jump over pieces.
  test("*Only* knights can jump over pieces"):
    // create board - put a pawn White @ f6
    val onlyKnightsJumpBoard = board.putPieceAt(Pawn(White), Position('f', 6))

    // pawn - Black @ f7 -> f5
      // confirm f6 occupied
    val pawnOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('f', 7))
    assert(pawnOpt.isDefined)
    assert(pawnOpt.get.isInstanceOf[Pawn])
    val pawn: Pawn = pawnOpt.get.asInstanceOf[Pawn]
    val pawnMove: Move = Move(Position('f', 7), Position('f', 5), pawn.color, isCapture = false)

    val pawnBlockOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('f', 6))
    assert(pawnBlockOpt.isDefined)

    assert(!pawn.isValidMove(pawnMove, onlyKnightsJumpBoard))

    // rook - Black @ a8 -> a5
      // confirm a7 occupied
    val rookOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('a', 8))
    assert(rookOpt.isDefined)
    assert(rookOpt.get.isInstanceOf[Rook])
    val rook: Rook = rookOpt.get.asInstanceOf[Rook]
    val rookMove: Move = Move(Position('a', 8), Position('a', 5), rook.color, isCapture = false)

    val rookBlockOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('a', 7))
    assert(rookBlockOpt.isDefined)

    assert(!rook.isValidMove(rookMove, onlyKnightsJumpBoard))

    // bishop - White @ f1 -> c4
      // confirm e2 occupied
    val bishopOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('f', 1))
    assert(bishopOpt.isDefined)
    assert(bishopOpt.get.isInstanceOf[Bishop])
    val bishop: Bishop = bishopOpt.get.asInstanceOf[Bishop]
    val bishopMove: Move = Move(Position('f', 1), Position('c', 4), bishop.color, isCapture = false)

    val bishopBlockOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('e', 2))
    assert(bishopBlockOpt.isDefined)

    assert(!bishop.isValidMove(bishopMove, onlyKnightsJumpBoard))

    // queen - Black @ d8 -> d4
      // confirm d7 occupied
    val queenOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('d', 8))
    assert(queenOpt.isDefined)
    assert(queenOpt.get.isInstanceOf[Queen])
    val queen: Queen = queenOpt.get.asInstanceOf[Queen]
    val queenMove: Move = Move(Position('d', 8), Position('d', 4), queen.color, isCapture = false)

    val queenBlockOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('d', 7))
    assert(queenBlockOpt.isDefined)

    assert(!queen.isValidMove(queenMove, onlyKnightsJumpBoard))
    
    // king - White @ e1 -> e2
      // confirm e2 occupied
    val kingOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('e', 1))
    assert(kingOpt.isDefined)
    assert(kingOpt.get.isInstanceOf[King])
    val king: King = kingOpt.get.asInstanceOf[King]
    val kingMove: Move = Move(Position('e', 1), Position('e', 2), king.color, isCapture = false)

    val kingBlockOpt: Option[Piece] = onlyKnightsJumpBoard.getPieceAt(Position('e', 2))
    assert(kingBlockOpt.isDefined)

    assert(!king.isValidMove(kingMove, onlyKnightsJumpBoard))





  /////////////////////////////////////////////////
  // Additional Movement Tests: Classic
  /////////////////////////////////////////////////

  // Test 16: Bishop movement
  test("Bishops can move diagonally."):
    // Create board with Bishop @ d6
    val bishopMoveBoard = board.putPieceAt(Bishop(Black), Position('d', 6))
    
    // get Bishop
    val bishopOpt: Option[Piece] = bishopMoveBoard.getPieceAt(Position('d', 6))
    assert(bishopOpt.isDefined)
    assert(bishopOpt.get.isInstanceOf[Bishop])
    val bishop: Bishop = bishopOpt.get.asInstanceOf[Bishop]

    // Bishop can move diagonally: d6 -> h2, isCapture = true
      // confirm that pawn is in right location
    val pawnOpt: Option[Piece] = bishopMoveBoard.getPieceAt(Position('h', 2))
    assert(pawnOpt.isDefined)

    val diagonalMove: Move = Move(Position('d', 6), Position('h', 2), bishop.color, isCapture = true)
    assert(bishop.isValidMove(diagonalMove, bishopMoveBoard))

    // Bishop can ONLY move diagonally: d6 -> d3
    val nonDiagonalMove: Move = Move(Position('d', 6), Position('d', 3), bishop.color, isCapture = false)
    assert(!bishop.isValidMove(nonDiagonalMove, bishopMoveBoard))



  // Test 17: Rook movement
  test("Rooks can move forward/back and left/right"):
    // Create board with White root @ e4
    val rookMoveBoard = board.putPieceAt(Rook(White), Position('e', 4))

    // Get Rook
    val rookOpt: Option[Piece] = rookMoveBoard.getPieceAt(Position('e', 4))
    assert(rookOpt.isDefined)
    assert(rookOpt.get.isInstanceOf[Rook])
    val rook = rookOpt.get.asInstanceOf[Rook]

    // Rooks can move non-diagonally: e4xe7; e4-e3; e4-a4; e4-h4
      // Need to confirm e7 is occupied
    val pawnOpt = rookMoveBoard.getPieceAt(Position('e', 7))
    assert(pawnOpt.isDefined)

    val moveUp: Move = Move(Position('e', 4), Position('e', 7), rook.color, isCapture = true)
    val moveDown: Move = Move(Position('e', 4), Position('e', 3), rook.color, isCapture = false)
    val moveLeft: Move = Move(Position('e', 4), Position('a', 4), rook.color, isCapture = false)
    val moveRight: Move = Move(Position('e', 4), Position('h', 4), rook.color, isCapture = false)

    assert(rook.isValidMove(moveUp, rookMoveBoard))
    assert(rook.isValidMove(moveDown, rookMoveBoard))
    assert(rook.isValidMove(moveLeft, rookMoveBoard))
    assert(rook.isValidMove(moveRight, rookMoveBoard))

    // Rooks can ONLY move non-diagonally: e4 -> c6
    val diagonalMove: Move = Move(Position('e', 4), Position('c', 6), rook.color, isCapture = false)
    assert(!rook.isValidMove(diagonalMove, rookMoveBoard))


    
  // Test 18: Queen movement
  test("Queens can move forward/back, left/right, and diagonally."):
    // Create board with Black Queen @ d4
    val queenMoveBoard: Board = board.putPieceAt(Queen(Black), Position('d', 4))

    // Get Queen
    val queenOpt: Option[Piece] = queenMoveBoard.getPieceAt(Position('d', 4))
    assert(queenOpt.isDefined)
    assert(queenOpt.get.isInstanceOf[Queen])
    val queen = queenOpt.get.asInstanceOf[Queen]

    // Diagonal move: Qd4xf2
    val capturePiece1Opt: Option[Piece] = queenMoveBoard.getPieceAt(Position('f', 2))
    assert(capturePiece1Opt.isDefined)
    val diagonalMove: Move = Move(Position('d', 4), Position('f', 2), queen.color, isCapture = true)
    assert(queen.isValidMove(diagonalMove, queenMoveBoard))

    // Up-down move: Qd4xd2
    val capturePiece2Opt: Option[Piece] = queenMoveBoard.getPieceAt(Position('d', 4))
    assert(capturePiece2Opt.isDefined)
    val downMove: Move = Move(Position('d', 4), Position('d', 2), queen.color, isCapture = true)
    assert(queen.isValidMove(downMove, queenMoveBoard))

    // Left-right move: Qd4-a4
    val leftMove: Move = Move(Position('d', 4), Position('a', 4), queen.color, isCapture = false)
    assert(queen.isValidMove(leftMove, queenMoveBoard))



  // Test 19: King movement
  test("Kings may move one space in any direction."):
    // Create board with white king @ c4
    val kingMoveBoard: Board = board.putPieceAt(King(White), Position('c', 4))
 
    // Get King
    val kingOpt: Option[Piece] = kingMoveBoard.getPieceAt(Position('c', 4))
    assert(kingOpt.isDefined)
    assert(kingOpt.get.isInstanceOf[King])
    val king: King = kingOpt.get.asInstanceOf[King]

    // up: Kc4-c5
    val moveUp: Move = Move(Position('c', 4), Position('c', 5), king.color, isCapture = false)
    // up-right: Kc4-d5
    val moveUpRight: Move = Move(Position('c', 4), Position('d', 5), king.color, isCapture = false)
    // right: Kc4-d4
    val moveRight: Move = Move(Position('c', 4), Position('d', 4), king.color, isCapture = false)
    // down-right: Kc4-d3
    val moveDownRight: Move = Move(Position('c', 4), Position('d', 3), king.color, isCapture = false)
    // down: Kc4-c3
    val moveDown: Move = Move(Position('c', 4), Position('c', 3), king.color, isCapture = false)
    // down-left: Kc4-b3
    val moveDownLeft: Move = Move(Position('c', 4), Position('b', 3), king.color, isCapture = false)
    // left: Kc4-b4
    val moveLeft: Move = Move(Position('c', 4), Position('b', 4), king.color, isCapture = false)
    // up-left: Kc4-b5
    val moveUpLeft: Move = Move(Position('c', 4), Position('b', 5), king.color, isCapture = false)
    // invalid: Kc4-e4
    val invalidMove: Move = Move(Position('c', 4), Position('e', 4), king.color, isCapture = false)

    // assert moves
    assert(king.isValidMove(moveUp, kingMoveBoard))
    assert(king.isValidMove(moveUpRight, kingMoveBoard))
    assert(king.isValidMove(moveRight, kingMoveBoard))
    assert(king.isValidMove(moveDownRight, kingMoveBoard))
    assert(king.isValidMove(moveDown, kingMoveBoard))
    assert(king.isValidMove(moveDownLeft, kingMoveBoard))
    assert(king.isValidMove(moveLeft, kingMoveBoard))
    assert(king.isValidMove(moveUpLeft, kingMoveBoard))
    assert(!king.isValidMove(invalidMove, kingMoveBoard))





  /////////////////////////////////////////////////
  // Additional Movement Tests: Chess++
  /////////////////////////////////////////////////
  given variantBoard: Board = Board(true)

  // Test 20: SuperBishop movement
  test("SuperBishops have all the moves of a bishop but can also move one space left or right."):
    // Create board with Bishop @ d6
    val superBishBoard = variantBoard.putPieceAt(SuperBishop(Black), Position('d', 6))
    
    // get SuperBishop
    val superBishOpt: Option[Piece] = superBishBoard.getPieceAt(Position('d', 6))
    assert(superBishOpt.isDefined)
    assert(superBishOpt.get.isInstanceOf[SuperBishop])
    val superBish: SuperBishop = superBishOpt.get.asInstanceOf[SuperBishop]

    // SuperBishops can move diagonally: d6 -> h2, isCapture = true
      // confirm that pawn is in right location
    val pawnOpt: Option[Piece] = superBishBoard.getPieceAt(Position('h', 2))
    assert(pawnOpt.isDefined)

    val diagonalMove: Move = Move(Position('d', 6), Position('h', 2), superBish.color, isCapture = true)
    assert(superBish.isValidMove(diagonalMove, superBishBoard))

    // SuperBishop can move one space laterally - Sd6-c6
    val lateralMove: Move = Move(Position('d', 6), Position('c', 6), superBish.color, isCapture = false)
    assert(superBish.isValidMove(lateralMove, superBishBoard))

    // SuperBishop can't move more than one space laterally
    val nonDiagonalMove: Move = Move(Position('d', 6), Position('f', 6), superBish.color, isCapture = false)
    assert(!superBish.isValidMove(nonDiagonalMove, superBishBoard))



  // Test 21: Creeper King movement
  test("Creeper kings explode their surroundings when they make their " +
       "first capture, and then transform into a standard king."):
    // Create board - var
      // Black C: d5 -> e5
    var creeperBoard: Board = variantBoard.putPieceAt(Creeper(Black), Position('d', 5))
      // White S: d6
    creeperBoard = creeperBoard.putPieceAt(SuperBishop(White), Position('d', 6))
      // White R: e6
    creeperBoard = creeperBoard.putPieceAt(Rook(White), Position('e', 6))
      // White Q: f6
    creeperBoard = creeperBoard.putPieceAt(Queen(White), Position('f', 6))
      // Black S: f5 - to confirm that pieces of same color are NOT exploded
    creeperBoard = creeperBoard.putPieceAt(SuperBishop(Black), Position('f', 5))
      // White #: f4 
    creeperBoard = creeperBoard.putPieceAt(ProbabilisticPawn(White), Position('f', 4))
      // White R: e4
    creeperBoard = creeperBoard.putPieceAt(Rook(White), Position('e', 4))
      // White B: d4
    creeperBoard = creeperBoard.putPieceAt(Bishop(White), Position('d', 4))
      // White #: e5 - will be captured
    creeperBoard = creeperBoard.putPieceAt(ProbabilisticPawn(White), Position('e', 5))

    // Get Creeper @ d5
    val creeperOpt: Option[Piece] = creeperBoard.getPieceAt(Position('d', 5))
    assert(creeperOpt.isDefined && creeperOpt.get.isInstanceOf[Creeper], "The piece at d5 should be a Creeper.")
    val creeper: Creeper = creeperOpt.get.asInstanceOf[Creeper]

    // move: Cd5xe5
    val creeperMove: Move = Move(Position('d', 5), Position('e', 5), creeper.color, isCapture = true)
    // board = board.makeMove
    assert(creeper.isValidMove(creeperMove, creeperBoard))
    creeperBoard.makeMove(creeperMove) match // ChessTests.scala:744
      case Left(b) => creeperBoard = b
      case Right(ex) => println(ex.getMessage)

    // confirm C.isInstanceOf(King)
    // I'm not changing creeper - I'm taking it off the board and putting a King in its place.
    //assert(creeper.isInstanceOf[King] && !creeper.isInstanceOf[Creeper])
    val transformedCreeperOpt = creeperBoard.getPieceAt(Position('e', 5))
    assert(transformedCreeperOpt.isDefined && 
           transformedCreeperOpt.get.isInstanceOf[King] && 
           !transformedCreeperOpt.get.isInstanceOf[Creeper]
    )

    // confirm spots surrounding move.end are empty
    assert(!creeperBoard.getPieceAt(Position('d', 6)).isDefined)
    assert(!creeperBoard.getPieceAt(Position('e', 6)).isDefined)
    assert(!creeperBoard.getPieceAt(Position('f', 6)).isDefined)
    assert(creeperBoard.getPieceAt(Position('f', 5)).isDefined) // was occupied by a piece of the same color
    assert(!creeperBoard.getPieceAt(Position('f', 4)).isDefined)
    assert(!creeperBoard.getPieceAt(Position('e', 4)).isDefined)
    assert(!creeperBoard.getPieceAt(Position('d', 4)).isDefined)

    println(s"Captured white pieces: ${White.capturedList.mkString(", ")}")
    // confirm White.capturedList.includes(S, R, Q, S, #, R, B, #)
    assert(White.capturedList.exists(_.isInstanceOf[Bishop]))
    assert(White.capturedList.exists(_.isInstanceOf[ProbabilisticPawn]))
    assert(White.capturedList.exists(_.isInstanceOf[Queen]))
    assert(White.capturedList.exists(_.isInstanceOf[Rook]))
    assert(White.capturedList.exists(_.isInstanceOf[SuperBishop]))



  // Test 22: Creeper check by explosion
  test("If a Creeper could capture a piece next to a King, that other King is in check."): 
    // Create variant board with White Creeper @ g6
    val creeperCheckBoard = variantBoard.putPieceAt(Creeper(White), Position('g', 6))

    // Assert Creeper is defined
    val whiteCreeperOpt = creeperCheckBoard.getPieceAt(Position('g', 6))
    assert(whiteCreeperOpt.isDefined && whiteCreeperOpt.get.isInstanceOf[Creeper])
    val whiteCreeper = whiteCreeperOpt.get

    // Assert f7.isDefined
    val capturePieceOpt = creeperCheckBoard.getPieceAt(Position('f', 7))
    assert(capturePieceOpt.isDefined)

    // Assert move Cg6xf7 - explosion would capture Black King @ e8
    val whiteCreeperMove: Move = Move(Position('g', 6), Position('f', 7), White, isCapture = true)
    assert(whiteCreeper.isValidMove(whiteCreeperMove, creeperCheckBoard))

    // Assert Black King .isInCheck
    val blackKingOpt = creeperCheckBoard.getPieceAt(Position('e', 8))
    assert(blackKingOpt.isDefined && blackKingOpt.get.isInstanceOf[Creeper])
    val blackKing = blackKingOpt.get.asInstanceOf[Creeper]
    assert(blackKing.isInCheck(creeperCheckBoard))





  /////////////////////////////////////////////////
  // Castling Tests
  /////////////////////////////////////////////////
  // Test 23: Kingside castling
  test("Kingside castle."):
    // create board without piece @ f1, g1
    val kingsideCastlingBoard = Board(false).removePieceAt(Position('f', 1)).removePieceAt(Position('g', 1))

    // confirm King @ e1, Rook @ h1, f1 & g1 empty
    val kingOpt = kingsideCastlingBoard.getPieceAt(Position('e', 1))
    assert(kingOpt.isDefined && kingOpt.get.isInstanceOf[King])
    val king = kingOpt.get.asInstanceOf[King]

    val rookOpt = kingsideCastlingBoard.getPieceAt(Position('h', 1))
    assert(rookOpt.isDefined && rookOpt.get.isInstanceOf[Rook])

    val bishopOpt = kingsideCastlingBoard.getPieceAt(Position('f', 1))
    assert(!bishopOpt.isDefined)

    val knightOpt = kingsideCastlingBoard.getPieceAt(Position('g', 1))
    assert(!knightOpt.isDefined)    

    // make kingside castling move
    val input: String = "0-0"
    val kingsideCastlingOpt: Option[Move] = MoveParser.parse(input, White)(using kingsideCastlingBoard)
    assert(kingsideCastlingOpt.isDefined)
    val kingsideCastlingMove = kingsideCastlingOpt.get

    // Assert start, end, isCastle
    assertEquals(kingsideCastlingMove.start, Position('e', 1))
    assertEquals(kingsideCastlingMove.end, Position('g', 1))
    assert(kingsideCastlingMove.isCastle)

    // Assert move isValid
    assert(king.isValidMove(kingsideCastlingMove, kingsideCastlingBoard))

    // Make move, assert pieces are at correct spot
    val afterKingsideCastle: Board =  kingsideCastlingBoard.makeMove(kingsideCastlingMove) match
      case Left(b) => b
      case Right(ex) => 
        println(ex.getMessage())
        kingsideCastlingBoard

    val kingAfterMoveOpt = afterKingsideCastle.getPieceAt(Position('g', 1))
    val rookAfterMoveOpt = afterKingsideCastle.getPieceAt(Position('f', 1))

    assert(kingAfterMoveOpt.isDefined && kingAfterMoveOpt.get.isInstanceOf[King])
    assert(rookAfterMoveOpt.isDefined && rookAfterMoveOpt.get.isInstanceOf[Rook])



  // Test 24: Queenside castling
  test("Queenside castle."):
    // Create classic board - empty @ b8, c8, d8
    val queensideCastleBoard = Board(false).removePieceAt(Position('b', 8)).removePieceAt(Position('c', 8)).removePieceAt(Position('d', 8))

    // assert King @ e8, Rook @ a8
    val kingOpt = queensideCastleBoard.getPieceAt(Position('e', 8))
    val rookOpt = queensideCastleBoard.getPieceAt(Position('a', 8))

    assert(kingOpt.isDefined && kingOpt.get.isInstanceOf[King])
    assert(rookOpt.isDefined && rookOpt.get.isInstanceOf[Rook])

    val king = kingOpt.get.asInstanceOf[King]

    // assert b8, c8, d8 are empty
    val knightOpt = queensideCastleBoard.getPieceAt(Position('b', 8))
    val bishopOpt = queensideCastleBoard.getPieceAt(Position('c', 8))
    val queenOpt = queensideCastleBoard.getPieceAt(Position('d', 8))

    assert(!knightOpt.isDefined)    
    assert(!bishopOpt.isDefined)
    assert(!queenOpt.isDefined)

    // make move object
    val input = "0-0-0"
    val queeensideCastleOpt: Option[Move] = MoveParser.parse(input, Black)(using queensideCastleBoard)
    assert(queeensideCastleOpt.isDefined)
    val queensideCastleMove = queeensideCastleOpt.get

    // assert start, end, isCastle
    assertEquals(queensideCastleMove.start, Position('e', 8))
    assertEquals(queensideCastleMove.end, Position('c', 8))
    assert(queensideCastleMove.isCastle)

    // assert isValidMove
    assert(king.isValidMove(queensideCastleMove, queensideCastleBoard))

    // call board.makeMove
    val afterQueensideCastle: Board =  queensideCastleBoard.makeMove(queensideCastleMove) match
      case Left(b) => b
      case Right(ex) => 
        println(ex.getMessage())
        queensideCastleBoard

    val kingAfterMoveOpt = afterQueensideCastle.getPieceAt(Position('c', 8))
    val rookAfterMoveOpt = afterQueensideCastle.getPieceAt(Position('d', 8))

    assert(kingAfterMoveOpt.isDefined && kingAfterMoveOpt.get.isInstanceOf[King])
    assert(rookAfterMoveOpt.isDefined && rookAfterMoveOpt.get.isInstanceOf[Rook])


  /////////////////////////////////////////////////
  // END OF GAME TESTS
  /////////////////////////////////////////////////
  // Test 25: Need to move out of check if possible
  test("If a player is in check, the only legal moves take them out of check."):
    // Create board: classic
    var checkBoard: Board = Board(false)
    
    // Moves:
      //  Turn  |  White  |  Black
      //    1   |  e2-e4  |  c7-c6
      //    2   |  h2-h3  | Qd8-a5
      //    3   |  h3-h4  | Qa5xd2+

    val movesToCheck: List[(String, Color)] = List(
      ("e2-e4", White), ("c7-c6", Black),
      ("h2-h3", White), ("Qd8-a5", Black),
      ("h3-h4", White), ("Qa5xd2", Black)
    )

    println(s"\nBefore moves leading to check:\n${checkBoard.show}\n")

    for {
      (input, color) <- movesToCheck
    } do {
      val move = MoveParser.parse(input, color)(using checkBoard).get
      checkBoard = checkBoard.makeMove(move) match
        case Left(b) => b
        case Right(ex) =>
          println(ex.getMessage)
          checkBoard
    }

    println(s"\nAfter moves leading to check:\n${checkBoard.show}\n")

    val whiteKingOpt = checkBoard.getPieceAt(Position('e', 1))
    assert(whiteKingOpt.isDefined && whiteKingOpt.get.isInstanceOf[King])
    val whiteKing = whiteKingOpt.get.asInstanceOf[King]

    println(s"\nConfirming check: ${whiteKing.isInCheck(checkBoard)}\n" + 
            s"Confirming NOT in checkmate: ${!whiteKing.isInCheckmate(checkBoard)}")
    assert(whiteKing.isInCheck(checkBoard) && !whiteKing.isInCheckmate(checkBoard))

    // Have confirmed that we're in check - need to confirm that we can only move out of check
    val validMoveBishop: Move = Move(Position('c', 1), Position('d', 2), White, isCapture = true) //Bc1xd2
    val validMoveQueen: Move = Move(Position('d', 1), Position('d', 2), White, isCapture = true) //Bc1xd2
    val validMoveKing: Move = Move(Position('e', 1), Position('d', 2), White, isCapture = true) //Bc1xd2

    val bishopOpt = checkBoard.getPieceAt(Position('c', 1))
    val queenOpt = checkBoard.getPieceAt(Position('d', 1))

    assert(bishopOpt.isDefined && bishopOpt.get.isInstanceOf[Bishop])
    assert(queenOpt.isDefined && queenOpt.get.isInstanceOf[Queen])

    val bishop = bishopOpt.get.asInstanceOf[Bishop]
    val queen = queenOpt.get.asInstanceOf[Queen]

    assert(bishop.isValidMove(validMoveBishop, checkBoard))
    assert(queen.isValidMove(validMoveQueen, checkBoard))
    assert(whiteKing.isValidMove(validMoveKing, checkBoard))

    val blackQueenOpt: Option[Piece] = checkBoard.getPieceAt(Position('d', 2))
    // Confirm that an invalid move won't work, because it doesn't get the king out of check
    println(s"Black Queen at d2?: ${blackQueenOpt.isDefined && blackQueenOpt.get.isInstanceOf[Queen] && blackQueenOpt.get.color == Black}")
    val invalidMove: Move = Move(Position('e', 1), Position('e', 2), White, isCapture = false) //Ke1-e2
    println(s"Testing move $invalidMove")
    println(s"makeMove.(invalidMove) result: ${checkBoard.makeMove(invalidMove)}")
    assertEquals(checkBoard.makeMove(invalidMove), Right(InvalidMoveError("The move puts your king in check.")))

  // Test 26: Detects checkmates
  test("The game detects checkmates."):
    // Will be making the Fool's Mate
      //  Turn  |  White  |  Black
      //    1   |  f2-f3  |  e7-e5
      //    2   |  g2-g4  | Qd8-h4#

    var checkmateBoard = Board(false)

    val foolsMate: List[(String, Color)] = List(
      ("f2-f3", White), ("e7-e6", Black),
      ("g2-g4", White), ("Qd8-h4", Black)
    )

    println(s"\nBefore moves leading to checkmate:\n${checkmateBoard.show}\n")

    for {
      (input, color) <- foolsMate
    } do {
      val move = MoveParser.parse(input, color)(using checkmateBoard).get
      checkmateBoard = checkmateBoard.makeMove(move) match
        case Left(b) => b
        case Right(ex) =>
          println(ex.getMessage)
          checkmateBoard
    }

    println(s"\nAfter moves leading to check:\n${checkmateBoard.show}\n")

    val kingOpt = checkmateBoard.getPieceAt(Position('e', 1))
    assert(kingOpt.isDefined && kingOpt.get.isInstanceOf[King])
    val king = kingOpt.get.asInstanceOf[King]

    assert(king.isInCheckmate(checkmateBoard))
    assert(checkmateBoard.isGameOver)

  // Test 27: Resigning
  test("The game supports resigning."):
    val resignBoard = Board(false)

    val input = "resign"
    val resignParser = MoveParser.parse(input, White)(using resignBoard)

    assert(!resignParser.isDefined)
    assert(resignBoard.isGameOver)
end ChessTests
