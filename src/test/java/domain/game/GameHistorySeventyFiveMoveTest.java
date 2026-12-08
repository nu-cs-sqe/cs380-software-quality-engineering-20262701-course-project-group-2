package domain.game;

import domain.GameHistory;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameHistorySeventyFiveMoveTest {

    @Test
    public void IsSeventyFiveMoveDraw_149QuietHalfMoves_ReturnFalse() {
        GameHistory history = new GameHistory();
        recordQuietHalfMoves(history, 149);

        boolean expected = false;
        boolean actual = history.isSeventyFiveMoveDraw();

        assertEquals(expected, actual);
    }

    @Test
    public void IsSeventyFiveMoveDraw_150QuietHalfMoves_ReturnTrue() {
        GameHistory history = new GameHistory();
        recordQuietHalfMoves(history, 150);

        boolean expected = true;
        boolean actual = history.isSeventyFiveMoveDraw();

        assertEquals(expected, actual);
    }

    @Test
    public void IsSeventyFiveMoveDraw_PawnMoveAfter149QuietHalfMoves_ResetCount() {
        GameHistory history = new GameHistory();
        recordQuietHalfMoves(history, 149);
        history.recordHalfMove(new Pawn(PieceColor.WHITE), false);
        recordQuietHalfMoves(history, 1);

        boolean expected = false;
        boolean actual = history.isSeventyFiveMoveDraw();

        assertEquals(expected, actual);
    }

    @Test
    public void IsSeventyFiveMoveDraw_CaptureAfter149QuietHalfMoves_ResetCount() {
        GameHistory history = new GameHistory();
        recordQuietHalfMoves(history, 149);
        history.recordHalfMove(new Knight(PieceColor.WHITE), true);
        recordQuietHalfMoves(history, 1);

        boolean expected = false;
        boolean actual = history.isSeventyFiveMoveDraw();

        assertEquals(expected, actual);
    }

    private static void recordQuietHalfMoves(GameHistory history, int count) {
        for (int halfMove = 0; halfMove < count; halfMove++) {
            history.recordHalfMove(new Knight(PieceColor.WHITE), false);
        }
    }
}
