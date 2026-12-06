package domain.game;

import domain.GameHistory;
import domain.Location;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GameHistoryTest {

    // GH1
    @Test
    public void GetEnPassantTarget_NoMoves_ReturnNull() {
        GameHistory history = new GameHistory();
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH2
    @Test
    public void RecordMove_WhitePawnDoubleAdvance_BlackCanCaptureOnly() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.WHITE,
                new Location(4, 6), new Location(4, 4));
        assertEquals(new Location(4, 5), history.getEnPassantTarget(PieceColor.BLACK));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH3
    @Test
    public void RecordMove_BlackPawnDoubleAdvance_WhiteCanCaptureOnly() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.BLACK,
                new Location(3, 1), new Location(3, 3));
        assertEquals(new Location(3, 2), history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH4
    @Test
    public void RecordMove_OneSquarePawnAdvance_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.BLACK,
                new Location(3, 2), new Location(3, 3));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }
}
