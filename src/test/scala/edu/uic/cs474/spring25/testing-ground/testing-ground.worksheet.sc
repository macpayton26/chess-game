/* import edu.uic.cs474.spring25.homework2.board.{Move, Position, Board, Black, White}
import edu.uic.cs474.spring25.homework2.pieces.{Piece}
import edu.uic.cs474.spring25.homework2.pieces.variants.{Creeper, ProbabilisticPawn}

val variantBoard = Board(true)

var creeperBoard: Board = variantBoard.putPieceAt(Creeper(Black), Position('d', 5))
creeperBoard = creeperBoard.putPieceAt(ProbabilisticPawn(White), Position('e', 5))

val captureOpt = creeperBoard.getPieceAt(Position('e', 5))
captureOpt.isDefined && captureOpt.get.isInstanceOf[ProbabilisticPawn]
val capture = captureOpt.get.asInstanceOf[ProbabilisticPawn]

val creeperOpt: Option[Piece] = creeperBoard.getPieceAt(Position('d', 5))
creeperOpt.isDefined && creeperOpt.get.isInstanceOf[Creeper]
val creeper: Creeper = creeperOpt.get.asInstanceOf[Creeper]

capture.color
creeper.color

val creeperMove: Move = Move(Position('d', 5), Position('e', 5), creeper.color, isCapture = true)
creeper.isValidMove(creeperMove, creeperBoard)
creeper.captureMove(creeperMove, creeperBoard)
 
if creeper.isValidMove(creeperMove, creeperBoard) then
    creeperBoard.makeMove(creeperMove) match // ChessTests.scala:743
        case Left(b) => creeperBoard = b
        case Right(ex) => println(ex.getMessage)

creeper
creeperBoard.getPieceAt(Position('e', 5)).get */