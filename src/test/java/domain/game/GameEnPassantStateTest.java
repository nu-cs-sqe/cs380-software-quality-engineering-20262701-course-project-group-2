package domain.game;

import domain.Board;
import domain.Game;
import domain.GameHistory;
import domain.Location;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Rook;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameEnPassantStateTest {

    // GEP13
    @Test
    public void EnPassant_SkipCapture_PawnRemainsAndOpportunityExpires() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        assertTrue(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
        game.movePiece(new Location(4, 7), new Location(5, 7));

        assertEquals(PieceColor.BLACK, game.getBoardSnapshot()[3][3].getColor());
        assertFalse(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
    }

    // GEP22
    @Test
    public void EnPassant_OpensRookLine_ReportsCheck() {
        Game game = gameWith(
                square(6, 7, new King(PieceColor.WHITE)),
                square(7, 3, new King(PieceColor.BLACK)),
                square(0, 3, new Rook(PieceColor.WHITE)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(5, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(5, 1), new Location(5, 3));
        game.switchTurn();
        assertFalse(game.isInCheck(PieceColor.BLACK));

        game.movePiece(new Location(4, 3), new Location(5, 2));

        assertNull(game.getBoardSnapshot()[3][5]);
        assertTrue(game.isInCheck(PieceColor.BLACK));
    }

    // GEP23
    @Test
    public void EnPassant_MoveThenSwitchTurn_ExactlyOnce() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        game.movePiece(new Location(4, 3), new Location(3, 2));
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertEquals(PieceColor.WHITE, game.getBoardSnapshot()[2][3].getColor());
        assertNull(game.getBoardSnapshot()[3][3]);
        game.switchTurn();
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    @Test
    public void EnPassant_CrossedSquareOccupied_NotEligible() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 2, new Bishop(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        // Synthetic invalid advance: Game.movePiece() delegates move legality to its caller.
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();

        assertFalse(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
        assertEquals(PieceColor.BLACK, game.getBoardSnapshot()[3][3].getColor());
    }

    @Test
    public void EnPassant_PawnDeclinesCapture_SecondPawnCannotCaptureLater() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(2, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        assertTrue(game.getLegalMoves(new Location(2, 3)).contains(new Location(3, 2)));

        game.movePiece(new Location(4, 3), new Location(4, 2));

        assertEquals(PieceColor.BLACK, game.getBoardSnapshot()[3][3].getColor());
        assertFalse(game.getLegalMoves(new Location(2, 3)).contains(new Location(3, 2)));
    }

    @Test
    public void EnPassant_EmptyOriginRejected_PreservesPawnAndEligibility() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();

        assertThrows(IllegalArgumentException.class,
                () -> game.movePiece(new Location(0, 2), new Location(3, 3)));
        assertEquals(PieceColor.BLACK, game.getBoardSnapshot()[3][3].getColor());
        assertTrue(game.getLegalMoves(new Location(4, 3)).contains(new Location(3, 2)));
    }

    @Test
    public void EnPassant_MissingCapturedPawn_NoCapture() throws ReflectiveOperationException {
        Game game = whiteCaptureAvailable();
        Location from = new Location(4, 3);
        Location target = new Location(3, 2);
        assertTrue(game.getLegalMoves(from).contains(target));

        internalBoard(game).removePiece(new Location(3, 3));

        assertFalse(game.getLegalMoves(from).contains(target));
    }

    @Test
    public void EnPassant_NonPawnAtVictimSquare_NoCapture() throws ReflectiveOperationException {
        Game game = whiteCaptureAvailable();
        Location from = new Location(4, 3);
        Location target = new Location(3, 2);
        assertTrue(game.getLegalMoves(from).contains(target));

        internalBoard(game).replacePiece(new Location(3, 3), new Bishop(PieceColor.BLACK));

        assertFalse(game.getLegalMoves(from).contains(target));
    }

    @Test
    public void EnPassant_FriendlyPawnAtVictimSquare_NoCapture()
            throws ReflectiveOperationException {
        Game game = whiteCaptureAvailable();
        Location from = new Location(4, 3);
        Location target = new Location(3, 2);
        assertTrue(game.getLegalMoves(from).contains(target));

        internalBoard(game).replacePiece(new Location(3, 3), new Pawn(PieceColor.WHITE));

        assertFalse(game.getLegalMoves(from).contains(target));
    }

    @Test
    public void EnPassant_WrongTargetRank_NoCapture() throws ReflectiveOperationException {
        Game game = whiteCaptureAvailable();
        Location from = new Location(4, 3);
        assertTrue(game.getLegalMoves(from).contains(new Location(3, 2)));

        setEnPassantTarget(game, new Location(3, 4));

        assertFalse(game.getLegalMoves(from).contains(new Location(3, 4)));
    }

    private static Game whiteCaptureAvailable() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );
        game.switchTurn();
        game.movePiece(new Location(3, 1), new Location(3, 3));
        game.switchTurn();
        return game;
    }

    private static Board internalBoard(Game game) throws ReflectiveOperationException {
        Field boardField = Game.class.getDeclaredField("board");
        boardField.setAccessible(true);
        return (Board) boardField.get(game);
    }

    private static void setEnPassantTarget(Game game, Location target)
            throws ReflectiveOperationException {
        Field historyField = Game.class.getDeclaredField("history");
        historyField.setAccessible(true);
        GameHistory history = (GameHistory) historyField.get(game);
        Field targetField = GameHistory.class.getDeclaredField("enPassantTarget");
        targetField.setAccessible(true);
        targetField.set(history, target);
    }
}
