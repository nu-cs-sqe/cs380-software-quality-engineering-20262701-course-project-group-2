package domain.game;

import domain.GameHistory;
import domain.Location;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        history.recordMove(new Pawn(PieceColor.WHITE),
                new Location(4, 6), new Location(4, 4));
        assertEquals(new Location(4, 5), history.getEnPassantTarget(PieceColor.BLACK));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH3
    @Test
    public void RecordMove_BlackPawnDoubleAdvance_WhiteCanCaptureOnly() {
        GameHistory history = new GameHistory();
        history.recordMove(new Pawn(PieceColor.BLACK),
                new Location(3, 1), new Location(3, 3));
        assertEquals(new Location(3, 2), history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH4
    @Test
    public void RecordMove_OneSquarePawnAdvance_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(new Pawn(PieceColor.BLACK),
                new Location(3, 2), new Location(3, 3));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH5
    @Test
    public void RecordMove_KnightTwoRowMove_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(new Knight(PieceColor.WHITE),
                new Location(6, 7), new Location(5, 5));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH6
    @Test
    public void RecordMove_DifferentNextMove_ExpiresTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(new Pawn(PieceColor.BLACK),
                new Location(3, 1), new Location(3, 3));
        history.recordMove(new Knight(PieceColor.WHITE),
                new Location(6, 7), new Location(5, 5));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH7
    @Test
    public void RecordMove_NewPawnJump_ReplacesEarlierTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(new Pawn(PieceColor.BLACK),
                new Location(3, 1), new Location(3, 3));
        history.recordMove(new Pawn(PieceColor.WHITE),
                new Location(4, 6), new Location(4, 4));
        assertEquals(new Location(4, 5), history.getEnPassantTarget(PieceColor.BLACK));
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH8
    @Test
    public void RecordMove_DoubleAdvanceOutsideStartRank_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(new Pawn(PieceColor.WHITE),
                new Location(4, 5), new Location(4, 3));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    // GH9 - A diagonal two-rank move cannot establish an en passant target.
    @Test
    public void RecordMove_PawnDiagonalDoubleAdvance_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(new Pawn(PieceColor.BLACK),
                new Location(3, 1), new Location(4, 3));

        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
    }

    // GH10 - The pawn must move exactly two ranks, even from its start rank.
    @Test
    public void RecordMove_PawnFromStartRankSingleAdvance_NoTarget() {
        GameHistory history = new GameHistory();
        history.recordMove(new Pawn(PieceColor.WHITE),
                new Location(4, 6), new Location(4, 5));

        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }

    @Test
    public void CanCastle_NewHistory_AllFourHomesTrue() {
        GameHistory history = new GameHistory();

        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void CanCastle_NonHomeSquare_ReturnFalse() {
        GameHistory history = new GameHistory();

        assertFalse(history.canCastle(new Location(4, 0)));
        assertFalse(history.canCastle(new Location(4, 7)));
        assertFalse(history.canCastle(new Location(3, 3)));
    }

    @Test
    public void CanCastle_KingMoves_AllRightsLost() {
        GameHistory history = new GameHistory();
        history.recordMove(new King(PieceColor.WHITE),
                new Location(4, 7), new Location(4, 6));

        assertFalse(history.canCastle(new Location(0, 7)));
        assertFalse(history.canCastle(new Location(7, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
    }

    @Test
    public void CanCastle_KingSideRookMoves_OnlyKingSideLost() {
        GameHistory history = new GameHistory();
        history.recordMove(new Rook(PieceColor.WHITE),
                new Location(7, 7), new Location(7, 3));

        assertFalse(history.canCastle(new Location(7, 7)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
    }

    @Test
    public void CanCastle_QueenSideRookMoves_OnlyQueenSideLost() {
        GameHistory history = new GameHistory();
        history.recordMove(new Rook(PieceColor.WHITE),
                new Location(0, 7), new Location(0, 3));

        assertFalse(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
    }

    @Test
    public void CanCastle_OtherPieceMoves_RightsUnchanged() {
        GameHistory history = new GameHistory();
        history.recordMove(new Knight(PieceColor.WHITE),
                new Location(6, 7), new Location(5, 5));

        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void CanCastle_RookReturnsHome_RightNotRestored() {
        GameHistory history = new GameHistory();
        history.recordMove(new Rook(PieceColor.WHITE),
                new Location(7, 7), new Location(7, 3));
        history.recordMove(new Rook(PieceColor.WHITE),
                new Location(7, 3), new Location(7, 7));

        assertFalse(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void DisallowCastling_WhiteKingMoves_BothWhiteRightsCleared() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new King(PieceColor.WHITE),
                new Location(4, 7), new Location(4, 6));

        assertFalse(history.canCastle(new Location(0, 7)));
        assertFalse(history.canCastle(new Location(7, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
    }

    @Test
    public void DisallowCastling_BlackKingMoves_BothBlackRightsCleared() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new King(PieceColor.BLACK),
                new Location(4, 0), new Location(4, 1));

        assertFalse(history.canCastle(new Location(0, 0)));
        assertFalse(history.canCastle(new Location(7, 0)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void DisallowCastling_WhiteKingMovesClearsWhiteRights() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new King(PieceColor.WHITE),
                new Location(4, 7), new Location(4, 6));

        assertFalse(history.canCastle(new Location(0, 7)));
        assertFalse(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void DisallowCastling_KingSideRookMoves_ClearsKingSideOnly() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new Rook(PieceColor.WHITE),
                new Location(7, 7), new Location(7, 3));

        assertFalse(history.canCastle(new Location(7, 7)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
    }

    @Test
    public void DisallowCastling_QueenSideRookMoves_ClearsQueenSideOnly() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new Rook(PieceColor.WHITE),
                new Location(0, 7), new Location(0, 3));

        assertFalse(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
    }

    @Test
    public void DisallowCastling_RookMovesFromNonHomeSquare_NoChange() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new Rook(PieceColor.WHITE),
                new Location(7, 5), new Location(7, 4));

        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void DisallowCastling_OtherPieceMoves_NoChange() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new Knight(PieceColor.WHITE),
                new Location(6, 7), new Location(5, 5));

        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void DisallowCastling_MoveOntoRookHomeSquare_ClearsThatRight() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new Queen(PieceColor.BLACK),
                new Location(3, 0), new Location(7, 0));

        assertFalse(history.canCastle(new Location(7, 0)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(7, 7)));
    }

    @Test
    public void DisallowCastling_RookLeavesOneHomeAndCapturesOther_ClearsBoth() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new Rook(PieceColor.WHITE),
                new Location(7, 7), new Location(7, 0));

        assertFalse(history.canCastle(new Location(7, 7)));
        assertFalse(history.canCastle(new Location(7, 0)));
        assertTrue(history.canCastle(new Location(0, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
    }

    @Test
    public void DisallowCastling_RepeatedCall_StaysCleared() {
        GameHistory history = new GameHistory();
        history.disallowCastling(new King(PieceColor.WHITE),
                new Location(4, 7), new Location(4, 6));
        history.disallowCastling(new King(PieceColor.WHITE),
                new Location(4, 7), new Location(4, 6));

        assertFalse(history.canCastle(new Location(0, 7)));
        assertFalse(history.canCastle(new Location(7, 7)));
        assertTrue(history.canCastle(new Location(0, 0)));
        assertTrue(history.canCastle(new Location(7, 0)));
    }

    @Test
    public void GetCastlingRightsKey_NewHistory_ReturnAllRights() {
        GameHistory history = new GameHistory();

        assertEquals("KQkq", history.getCastlingRightsKey());
    }

    @Test
    public void GetCastlingRightsKey_BothKingsMoved_ReturnNoRights() {
        GameHistory history = new GameHistory();
        history.recordMove(new King(PieceColor.WHITE),
                new Location(4, 7), new Location(4, 6));
        history.recordMove(new King(PieceColor.BLACK),
                new Location(4, 0), new Location(4, 1));

        assertEquals("-", history.getCastlingRightsKey());
    }
}
