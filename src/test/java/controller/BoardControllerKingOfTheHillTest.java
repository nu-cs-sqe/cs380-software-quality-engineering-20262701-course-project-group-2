package controller;

import domain.Board;
import domain.Game;
import domain.GameMode;
import domain.GameResult;
import domain.Location;
import domain.piece.King;
import domain.piece.PieceColor;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardControllerKingOfTheHillTest {

    // KHC1
    @Test
    public void WhiteKingCenterMove_ReturnsHillVictory() {
        Board board = boardWithKings(new Location(3, 5), new Location(7, 0));
        BoardController controller = new BoardController(
                new Game(board, GameMode.KING_OF_THE_HILL));
        controller.handleSquareClick(new Location(3, 5));
        assertTrue(controller.getHighlightedSquares().contains(new Location(3, 4)));
        controller.handleSquareClick(new Location(3, 4));
        assertEquals(PieceColor.WHITE,
                controller.getBoardSnapshot()[4][3].getColor());
        assertEquals(GameResult.WHITE_WINS_KING_OF_THE_HILL, controller.getResult());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
    }

    private static Board boardWithKings(Location white, Location black) {
        Board board = new Board();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                board.removePiece(new Location(column, row));
            }
        }
        board.replacePiece(white, new King(PieceColor.WHITE));
        board.replacePiece(black, new King(PieceColor.BLACK));
        return board;
    }
}
