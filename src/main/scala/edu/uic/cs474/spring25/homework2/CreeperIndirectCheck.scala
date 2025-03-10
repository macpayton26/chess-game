package edu.uic.cs474.spring25.homework2
import edu.uic.cs474.spring25.homework2.board.{Move, Position, Board, Black, White}
import edu.uic.cs474.spring25.homework2.pieces.{Piece}
import edu.uic.cs474.spring25.homework2.pieces.variants.{Creeper, ProbabilisticPawn}

//@main
def anything(arg: String*): Unit =
    val variantBoard = Board(true)

    var creeperBoard: Board = variantBoard.putPieceAt(Creeper(Black), Position('d', 5))
    creeperBoard = creeperBoard.putPieceAt(ProbabilisticPawn(White), Position('e', 5))

    val captureOpt = creeperBoard.getPieceAt(Position('e', 5))
    captureOpt.isDefined && captureOpt.get.isInstanceOf[ProbabilisticPawn]
    val capture = captureOpt.get.asInstanceOf[ProbabilisticPawn]

    val creeperOpt: Option[Piece] = creeperBoard.getPieceAt(Position('d', 5))
    creeperOpt.isDefined && creeperOpt.get.isInstanceOf[Creeper]
    val creeper: Creeper = creeperOpt.get.asInstanceOf[Creeper]

    println(s"${capture.symbol} at e5")
    println(s"${creeper.symbol} at d5")
    //capture.color
    //creeper.color

    val creeperMove: Move = Move(Position('d', 5), Position('e', 5), creeper.color, isCapture = true)
    println(s"Creeper move: $creeperMove")
    println(s"Creeper move valid: ${creeper.isValidMove(creeperMove, creeperBoard)}")

    if creeper.isValidMove(creeperMove, creeperBoard) then
        println(s"Creeper move: $creeperMove")
        creeperBoard.makeMove(creeperMove) match // ChessTests.scala:743
            case Left(b) => creeperBoard = b
            case Right(ex) => println(ex.getMessage)

    //creeper
    creeperBoard.getPieceAt(Position('e', 5)).get
