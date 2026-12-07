package controller;

import domain.Game;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardControllerCastleTest {

    private static final Location WHITE_KING = new Location(4, 7);
    private static final Location BLACK_KING = new Location(4, 0);
    private static final Location WHITE_KINGSIDE = new Location(6, 7);
    private static final Location BLACK_KINGSIDE = new Location(6, 0);

    @Test
    public void HandleSquareClick_ClearKingsidePath_HighlightCastleDestination() {
        BoardController controller = new BoardController(openKingside());

        controller.handleSquareClick(WHITE_KING);

        assertTrue(controller.getHighlightedSquares().contains(WHITE_KINGSIDE));
    }

    @Test
    public void HandleSquareClick_WhiteKingsideCastle_RelocateKingAndRook() {
        BoardController controller = new BoardController(openKingside());

        click(controller, WHITE_KING, WHITE_KINGSIDE);

        Piece[][] board = controller.getBoardSnapshot();
        assertEquals(PieceType.KING, board[7][6].getType());
        assertEquals(PieceType.ROOK, board[7][5].getType());
        assertEquals(PieceColor.WHITE, board[7][5].getColor());
        assertNull(board[7][4]);
        assertNull(board[7][7]);
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        assertNull(controller.getSelectedSquare());
        assertEquals(Set.of(), controller.getHighlightedSquares());
    }

    @Test
    public void HandleSquareClick_BlackKingsideCastle_RelocateKingAndRook() {
        BoardController controller = new BoardController(openBlackKingside());

        click(controller, BLACK_KING, BLACK_KINGSIDE);

        Piece[][] board = controller.getBoardSnapshot();
        assertEquals(PieceType.KING, board[0][6].getType());
        assertEquals(PieceType.ROOK, board[0][5].getType());
        assertEquals(PieceColor.BLACK, board[0][5].getColor());
        assertNull(board[0][4]);
        assertNull(board[0][7]);
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
    }

    @Test
    public void HandleSquareClick_CastleThenKingReturnsHome_NoCastleHighlight() {
        BoardController controller = new BoardController(openKingside());
        click(controller, WHITE_KING, WHITE_KINGSIDE);
        click(controller, new Location(0, 1), new Location(0, 2));
        click(controller, WHITE_KINGSIDE, WHITE_KING);
        click(controller, new Location(0, 2), new Location(0, 3));

        controller.handleSquareClick(WHITE_KING);

        assertFalse(controller.getHighlightedSquares().contains(WHITE_KINGSIDE));
    }

    private static Game openBlackKingside() {
        Game game = new Game();
        setUpMove(game, new Location(4, 6), new Location(4, 4));
        setUpMove(game, new Location(5, 0), new Location(2, 3));
        setUpMove(game, new Location(1, 6), new Location(1, 4));
        setUpMove(game, new Location(2, 3), new Location(5, 6));
        setUpMove(game, new Location(4, 4), new Location(4, 3));
        setUpMove(game, new Location(6, 1), new Location(6, 3));
        setUpMove(game, new Location(4, 3), new Location(4, 2));
        setUpMove(game, new Location(6, 0), new Location(6, 2));
        setUpMove(game, new Location(6, 6), new Location(5, 5));
        return game;
    }

    private static void setUpMove(Game game, Location from, Location to) {
        game.movePiece(from, to);
        game.switchTurn();
    }

    private static Game openKingside() {
        Game game = new Game();
        game.movePiece(new Location(6, 6), new Location(6, 4));
        game.movePiece(new Location(6, 1), new Location(6, 3));
        game.movePiece(new Location(5, 7), new Location(5, 5));
        game.movePiece(new Location(6, 3), new Location(6, 4));
        game.movePiece(new Location(6, 7), new Location(6, 5));
        game.movePiece(new Location(5, 1), new Location(5, 2));
        return game;
    }

    private static void click(BoardController controller, Location... squares) {
        for (Location square : squares) {
            controller.handleSquareClick(square);
        }
    }
}
