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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardControllerKingOfTheHillTest {

    // KHC4
    @Test
    public void GetGameMode_DelegatesSelectedMode() {
        BoardController classic = new BoardController(new Game());
        BoardController hill = new BoardController(new Game(GameMode.KING_OF_THE_HILL));
        assertEquals(GameMode.CLASSIC, classic.getGameMode());
        assertEquals(GameMode.KING_OF_THE_HILL, hill.getGameMode());
    }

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

    @Test
    public void BlackKingCenterMove_ReturnsHillVictory() {
        Board board = boardWithKings(new Location(7, 7), new Location(4, 2));
        Game game = new Game(board, GameMode.KING_OF_THE_HILL);
        game.switchTurn();
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 2));
        assertTrue(controller.getHighlightedSquares().contains(new Location(4, 3)));
        controller.handleSquareClick(new Location(4, 3));
        assertEquals(PieceColor.BLACK,
                controller.getBoardSnapshot()[3][4].getColor());
        assertEquals(GameResult.BLACK_WINS_KING_OF_THE_HILL, controller.getResult());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
    }

    @Test
    public void ClassicCenterMove_DoesNotEndGame() {
        Board board = boardWithKings(new Location(3, 5), new Location(7, 0));
        board.replacePiece(new Location(0, 7), new Rook(PieceColor.WHITE));
        BoardController controller = new BoardController(new Game(board, GameMode.CLASSIC));
        controller.handleSquareClick(new Location(3, 5));
        controller.handleSquareClick(new Location(3, 4));
        assertEquals(GameResult.IN_PROGRESS, controller.getResult());
    }

    // C30
    @Test
    public void HandleSquareClick_FinishedGame_IgnoresFurtherClicks() {
        Board board = boardWithKings(new Location(3, 5), new Location(7, 0));
        BoardController controller = new BoardController(
                new Game(board, GameMode.KING_OF_THE_HILL));
        controller.handleSquareClick(new Location(3, 5));
        controller.handleSquareClick(new Location(3, 4));
        assertEquals(GameResult.WHITE_WINS_KING_OF_THE_HILL, controller.getResult());

        controller.handleSquareClick(new Location(7, 0));

        assertNull(controller.getSelectedSquare());
        assertTrue(controller.getHighlightedSquares().isEmpty());
        assertEquals(PieceColor.BLACK, controller.getBoardSnapshot()[0][7].getColor());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[4][3].getColor());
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
