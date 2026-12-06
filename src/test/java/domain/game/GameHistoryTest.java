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

    // GH5
    @Test
    public void RecordMove_KnightTwoRowMove_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.KNIGHT, PieceColor.WHITE,
                new Location(6, 7), new Location(5, 5));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH6
    @Test
    public void RecordMove_DifferentNextMove_ExpiresTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.BLACK,
                new Location(3, 1), new Location(3, 3));
        history.recordMove(PieceType.KNIGHT, PieceColor.WHITE,
                new Location(6, 7), new Location(5, 5));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH7
    @Test
    public void RecordMove_NewPawnJump_ReplacesEarlierTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.BLACK,
                new Location(3, 1), new Location(3, 3));
        history.recordMove(PieceType.PAWN, PieceColor.WHITE,
                new Location(4, 6), new Location(4, 4));
        assertEquals(new Location(4, 5), history.getEnPassantTarget(PieceColor.BLACK));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH8
    @Test
    public void RecordMove_DoubleAdvanceOutsideStartRank_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.WHITE,
                new Location(4, 5), new Location(4, 3));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH9 - A diagonal two-rank move cannot establish an en passant target.
    @Test
    public void RecordMove_PawnDiagonalDoubleAdvance_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.BLACK,
                new Location(3, 1), new Location(4, 3));

        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH10 - The pawn must move exactly two ranks, even from its start rank.
    @Test
    public void RecordMove_PawnFromStartRankSingleAdvance_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(PieceType.PAWN, PieceColor.WHITE,
                new Location(4, 6), new Location(4, 5));

        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }
}
