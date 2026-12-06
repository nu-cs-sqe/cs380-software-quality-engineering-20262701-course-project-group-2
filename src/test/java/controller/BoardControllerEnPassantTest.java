package controller;

import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardControllerEnPassantTest {
    private Board emptyBoard() {
        Board board = new Board();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                board.removePiece(new Location(column, row));
            }
        }
        return board;
    }

    // CEP1
    @Test
    public void Controller_WhiteEnPassant_HighlightCaptureAndAdvanceTurn() {
        Board board = emptyBoard();
        board.replacePiece(new Location(4, 7), new King(PieceColor.WHITE));
        board.replacePiece(new Location(4, 0), new King(PieceColor.BLACK));
        board.replacePiece(new Location(4, 3), new Pawn(PieceColor.WHITE));
        board.replacePiece(new Location(3, 1), new Pawn(PieceColor.BLACK));
        Game game = new Game(board);
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 3));
        assertTrue(controller.getHighlightedSquares().contains(new Location(3, 2)));

        controller.handleSquareClick(new Location(3, 2));

        Piece[][] snapshot = controller.getBoardSnapshot();
        assertEquals(PieceColor.WHITE, snapshot[2][3].getColor());
        assertNull(snapshot[3][3]);
        assertNull(snapshot[3][4]);
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertNull(controller.getSelectedSquare());
        assertTrue(controller.getHighlightedSquares().isEmpty());
        assertFalse(controller.isPromotionPending());
    }

    // CEP2
    @Test
    public void Controller_BlackEnPassant_HighlightCaptureAndAdvanceTurn() {
        Board board = emptyBoard();
        board.replacePiece(new Location(4, 7), new King(PieceColor.WHITE));
        board.replacePiece(new Location(4, 0), new King(PieceColor.BLACK));
        board.replacePiece(new Location(4, 4), new Pawn(PieceColor.BLACK));
        board.replacePiece(new Location(3, 6), new Pawn(PieceColor.WHITE));
        Game game = new Game(board);
        game.movePiece(new Location(3, 6), new Location(3, 4));
        game.switchTurn();
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 4));
        assertTrue(controller.getHighlightedSquares().contains(new Location(3, 5)));

        controller.handleSquareClick(new Location(3, 5));

        Piece[][] snapshot = controller.getBoardSnapshot();
        assertEquals(PieceColor.BLACK, snapshot[5][3].getColor());
        assertNull(snapshot[4][3]);
        assertNull(snapshot[4][4]);
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertNull(controller.getSelectedSquare());
        assertTrue(controller.getHighlightedSquares().isEmpty());
        assertFalse(controller.isPromotionPending());
    }

    // CEP3
    @Test
    public void Controller_ExpiredEnPassant_DoesNotHighlightOrMove() {
        Board board = emptyBoard();
        board.replacePiece(new Location(4, 7), new King(PieceColor.WHITE));
        board.replacePiece(new Location(4, 0), new King(PieceColor.BLACK));
        board.replacePiece(new Location(4, 3), new Pawn(PieceColor.WHITE));
        board.replacePiece(new Location(3, 1), new Pawn(PieceColor.BLACK));
        Game game = new Game(board);
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        game.movePiece(new Location(4, 7), new Location(5, 7));
        game.switchTurn();
        game.movePiece(new Location(4, 0), new Location(5, 0));
        game.switchTurn();
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(4, 3));
        assertFalse(controller.getHighlightedSquares().contains(new Location(3, 2)));

        controller.handleSquareClick(new Location(3, 2));

        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[3][4].getColor());
        assertEquals(PieceColor.BLACK, controller.getBoardSnapshot()[3][3].getColor());
        assertNull(controller.getBoardSnapshot()[2][3]);
    }

    // CEP4
    @Test
    public void Controller_PinnedPawn_DoesNotHighlightIllegalEnPassant() {
        Board board = emptyBoard();
        board.replacePiece(new Location(7, 3), new King(PieceColor.WHITE));
        board.replacePiece(new Location(7, 0), new King(PieceColor.BLACK));
        board.replacePiece(new Location(0, 3), new Rook(PieceColor.BLACK));
        board.replacePiece(new Location(6, 3), new Pawn(PieceColor.WHITE));
        board.replacePiece(new Location(5, 1), new Pawn(PieceColor.BLACK));
        Game game = new Game(board);
        game.switchTurn();
        game.movePiece(new Location(5, 1), new Location(5, 3));
        game.switchTurn();
        BoardController controller = new BoardController(game);
        controller.handleSquareClick(new Location(6, 3));
        assertFalse(controller.getHighlightedSquares().contains(new Location(5, 2)));

        controller.handleSquareClick(new Location(5, 2));

        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[3][6].getColor());
        assertEquals(PieceColor.BLACK, controller.getBoardSnapshot()[3][5].getColor());
    }
}
