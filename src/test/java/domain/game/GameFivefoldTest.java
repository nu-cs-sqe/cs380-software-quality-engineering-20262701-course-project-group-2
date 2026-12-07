package domain.game;

import domain.Game;
import domain.GameResult;
import domain.Location;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static domain.game.GameHistoryFivefoldTest.currentPosition;
import static domain.game.GameHistoryFivefoldTest.history;
import static domain.game.GameHistoryFivefoldTest.knightCycle;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameFivefoldTest {
    private static final int FOUR_OCCURRENCES = 4;
    private static final int FIVE_OCCURRENCES = 5;

    // GRF1
    @Test
    public void NewGame_InitialPositionRecordedOnce() {
        Game game = new Game();
        assertEquals(1, history(game).getCurrentPositionCount());
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    // GRF2
    @Test
    public void GetResult_FourEquivalentPositions_InProgress() {
        Game game = new Game();
        repeatKnightCycles(game, 3);
        assertEquals(FOUR_OCCURRENCES, history(game).getCurrentPositionCount());
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
    }

    // GRF3
    @Test
    public void GetResult_FifthEquivalentPosition_Draw() {
        Game game = new Game();
        repeatKnightCycles(game, 4);
        assertEquals(FIVE_OCCURRENCES, history(game).getCurrentPositionCount());
        assertEquals(GameResult.DRAW_FIVEFOLD_REPETITION, game.getResult());
    }

    // GRF4
    @Test
    public void MovePiece_BeforeSwitchTurn_NotRecorded() {
        Game game = new Game();
        repeatKnightCycles(game, 3);
        game.movePiece(new Location(6, 7), new Location(5, 5));
        assertEquals(FOUR_OCCURRENCES, history(game).getCurrentPositionCount());
        assertEquals(GameResult.IN_PROGRESS, game.getResult());
        game.switchTurn();
        assertFalse(history(game).isFivefoldRepetition());
    }

    // GRF5
    @Test
    public void PromotePawn_RecordsFinalPromotedPositionOnly() {
        Game game = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(0, 1, new Pawn(PieceColor.WHITE)));
        game.movePiece(new Location(0, 1), new Location(0, 0));
        assertEquals(1, history(game).getCurrentPositionCount());
        game.promotePawn(new Location(0, 0), PieceType.QUEEN);
        game.switchTurn();
        assertEquals(1, history(game).getCurrentPositionCount());
        assertTrue(currentPosition(game).contains("WHITE_QUEEN"));
    }

    private static void repeatKnightCycles(Game game, int count) {
        for (int i = 0; i < count; i++) {
            knightCycle(game);
        }
    }
}
