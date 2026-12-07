package domain.game;

import domain.Game;
import domain.GameHistory;
import domain.Location;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Rook;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameHistoryFivefoldTest {
    private static final int FOUR_OCCURRENCES = 4;
    private static final int FIVE_OCCURRENCES = 5;
    private static final int SIX_OCCURRENCES = 6;

    // GHR1
    @Test
    public void RecordPosition_InitialPosition_RecordedOnce() {
        GameHistory history = new GameHistory();
        history.recordPosition("starting board:white");
        assertEquals(1, history.getCurrentPositionCount());
        assertFalse(history.isFivefoldRepetition());
    }

    // GHR2
    @Test
    public void RecordPosition_OneOccurrence_NoDraw() {
        GameHistory history = new GameHistory();
        history.recordPosition("A");
        assertFalse(history.isFivefoldRepetition());
    }

    // GHR3
    @Test
    public void RecordPosition_FourOccurrences_NoDraw() {
        GameHistory history = new GameHistory();
        record(history, "A", FOUR_OCCURRENCES);
        assertEquals(FOUR_OCCURRENCES, history.getCurrentPositionCount());
        assertFalse(history.isFivefoldRepetition());
    }

    // GHR4
    @Test
    public void RecordPosition_FiveOccurrences_Draw() {
        GameHistory history = new GameHistory();
        record(history, "A", FIVE_OCCURRENCES);
        assertTrue(history.isFivefoldRepetition());
    }

    // GHR5
    @Test
    public void RecordPosition_SixOccurrences_StillDraw() {
        GameHistory history = new GameHistory();
        record(history, "A", SIX_OCCURRENCES);
        assertTrue(history.isFivefoldRepetition());
    }

    // GHR6
    @Test
    public void RecordPosition_NonConsecutiveOccurrences_CountTogether() {
        GameHistory history = new GameHistory();
        for (String key : new String[] {"A", "B", "A", "C", "A", "B", "A", "C", "A"}) {
            history.recordPosition(key);
        }
        assertEquals(FIVE_OCCURRENCES, history.getCurrentPositionCount());
        assertTrue(history.isFivefoldRepetition());
    }

    // GHR7
    @Test
    public void RecordPosition_SameBoardDifferentTurn_DifferentPosition() {
        GameHistory history = new GameHistory();
        record(history, "board:WHITE", FOUR_OCCURRENCES);
        history.recordPosition("board:BLACK");
        assertEquals(1, history.getCurrentPositionCount());
        assertFalse(history.isFivefoldRepetition());
    }

    // GHR8
    @Test
    public void PositionKey_DifferentPieceSquare_DifferentPosition() {
        Game left = simpleBoard(new Knight(PieceColor.WHITE), 1, 7);
        Game right = simpleBoard(new Knight(PieceColor.WHITE), 2, 5);
        assertNotEquals(currentPosition(left), currentPosition(right));
    }

    // GHR9
    @Test
    public void PositionKey_DifferentPieceType_DifferentPosition() {
        Game knight = simpleBoard(new Knight(PieceColor.WHITE), 1, 7);
        Game rook = simpleBoard(new Rook(PieceColor.WHITE), 1, 7);
        assertNotEquals(currentPosition(knight), currentPosition(rook));
    }

    // GHR10
    @Test
    public void PositionKey_DifferentPieceColor_DifferentPosition() {
        Game white = simpleBoard(new Knight(PieceColor.WHITE), 1, 7);
        Game black = simpleBoard(new Knight(PieceColor.BLACK), 1, 7);
        assertNotEquals(currentPosition(white), currentPosition(black));
    }

    // GHR14
    @Test
    public void PositionKey_LegalEnPassantAvailable_DifferentPosition() {
        Game rights = enPassantReady(true);
        Game noRights = enPassantReady(false);
        assertNotEquals(currentPosition(rights), currentPosition(noRights));
    }

    // GHR15
    @Test
    public void PositionKey_NoAdjacentCaptor_EnPassantTargetIgnored() {
        Game withTarget = noAdjacentCapturer(true);
        Game withoutTarget = noAdjacentCapturer(false);
        assertEquals(currentPosition(withoutTarget), currentPosition(withTarget));
    }

    // GHR16
    @Test
    public void PositionKey_PinnedPawn_IllegalEnPassantIgnored() {
        Game withTarget = pinnedEnPassant(true);
        Game withoutTarget = pinnedEnPassant(false);
        assertEquals(currentPosition(withoutTarget), currentPosition(withTarget));
    }

    // GHR17
    @Test
    public void RecordMove_EnPassantWindowExpires_DifferentThenEquivalent() {
        GameHistory history = new GameHistory();
        history.recordPosition("A:noTarget");
        history.recordMove(new Pawn(PieceColor.BLACK), new Location(3, 1), new Location(3, 3));
        history.recordPosition("A:legalTarget");
        assertEquals(1, history.getCurrentPositionCount());
        history.recordMove(new Knight(PieceColor.WHITE), new Location(6, 7),
                new Location(5, 5));
        history.recordPosition("A:noTarget");
        assertEquals(2, history.getCurrentPositionCount());
    }

    // GHR18
    @Test
    public void PositionKey_DifferentMoveCount_SamePosition() {
        Game game = new Game();
        String original = currentPosition(game);
        knightCycle(game);
        assertEquals(original, currentPosition(game));
        assertEquals(2, history(game).getCurrentPositionCount());
    }

    // GHR19
    @Test
    public void Queries_DoNotRecordExtraPosition() {
        Game game = new Game();
        for (int i = 0; i < 3; i++) {
            knightCycle(game);
        }
        for (int i = 0; i < 8; i++) {
            game.getResult();
            game.getBoardSnapshot();
            game.isInCheck(PieceColor.WHITE);
            game.getLegalMoves(new Location(6, 7));
        }
        assertEquals(FOUR_OCCURRENCES, history(game).getCurrentPositionCount());
        assertFalse(history(game).isFivefoldRepetition());
    }

    // GHR20
    @Test
    public void PromotionPending_NoIntermediatePositionRecorded() {
        Game game = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(0, 1, new Pawn(PieceColor.WHITE)));
        game.movePiece(new Location(0, 1), new Location(0, 0));
        assertEquals(1, history(game).getCurrentPositionCount());
        game.promotePawn(new Location(0, 0), domain.piece.PieceType.QUEEN);
        game.switchTurn();
        assertEquals(1, history(game).getCurrentPositionCount());
        assertTrue(currentPosition(game).contains("WHITE_QUEEN"));
        assertFalse(currentPosition(game).contains("WHITE_PAWN"));
    }

    // GHR21
    @Test
    public void NewGame_ResetsCounts() {
        Game completed = new Game();
        for (int i = 0; i < 4; i++) {
            knightCycle(completed);
        }
        assertTrue(history(completed).isFivefoldRepetition());
        Game fresh = new Game();
        assertEquals(1, history(fresh).getCurrentPositionCount());
        assertFalse(history(fresh).isFivefoldRepetition());
    }

    // GHR22
    @Test
    public void PositionKey_AFileJump_NonPawnAdjacent_IgnoresTarget() {
        Game withTarget = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(1, 3, new Bishop(PieceColor.WHITE)),
                square(0, 1, new Pawn(PieceColor.BLACK)));
        withTarget.switchTurn();
        move(withTarget, new Location(0, 1), new Location(0, 3));

        Game withoutTarget = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(1, 3, new Bishop(PieceColor.WHITE)),
                square(0, 3, new Pawn(PieceColor.BLACK)));

        assertEquals(currentPosition(withoutTarget), currentPosition(withTarget));
    }

    // GHR23
    @Test
    public void PositionKey_HFileJump_WrongColorAdjacent_IgnoresTarget() {
        Game withTarget = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(6, 3, new Pawn(PieceColor.BLACK)),
                square(7, 1, new Pawn(PieceColor.BLACK)));
        withTarget.switchTurn();
        move(withTarget, new Location(7, 1), new Location(7, 3));

        Game withoutTarget = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(6, 3, new Pawn(PieceColor.BLACK)),
                square(7, 3, new Pawn(PieceColor.BLACK)));

        assertEquals(currentPosition(withoutTarget), currentPosition(withTarget));
    }

    @Test
    public void PositionKey_LeftmostCaptor_EnPassantKept() {
        Game withTarget = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(0, 3, new Pawn(PieceColor.WHITE)),
                square(1, 1, new Pawn(PieceColor.BLACK)));
        withTarget.switchTurn();
        move(withTarget, new Location(1, 1), new Location(1, 3));

        Game withoutTarget = gameWith(square(7, 7, new King(PieceColor.WHITE)),
                square(7, 0, new King(PieceColor.BLACK)),
                square(0, 3, new Pawn(PieceColor.WHITE)),
                square(1, 3, new Pawn(PieceColor.BLACK)));

        assertNotEquals(currentPosition(withoutTarget), currentPosition(withTarget));
    }

    private static void record(GameHistory history, String key, int count) {
        for (int i = 0; i < count; i++) {
            history.recordPosition(key);
        }
    }

    private static Game simpleBoard(domain.piece.Piece piece, int column, int row) {
        return gameWith(square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)), square(column, row, piece));
    }

    private static Game enPassantReady(boolean eligible) {
        Game game = gameWith(square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 3, new Pawn(PieceColor.WHITE)),
                square(3, eligible ? 1 : 3, new Pawn(PieceColor.BLACK)));
        if (eligible) {
            game.switchTurn();
            game.movePiece(new Location(3, 1), new Location(3, 3));
            game.switchTurn();
        }
        return game;
    }

    private static Game noAdjacentCapturer(boolean eligible) {
        Game game = gameWith(square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(3, eligible ? 1 : 3, new Pawn(PieceColor.BLACK)));
        if (eligible) {
            game.switchTurn();
            game.movePiece(new Location(3, 1), new Location(3, 3));
            game.switchTurn();
        }
        return game;
    }

    private static Game pinnedEnPassant(boolean eligible) {
        Game game = gameWith(square(4, 3, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK)),
                square(5, 3, new Pawn(PieceColor.WHITE)),
                square(7, 3, new Rook(PieceColor.BLACK)),
                square(6, eligible ? 1 : 3, new Pawn(PieceColor.BLACK)));
        if (eligible) {
            game.switchTurn();
            game.movePiece(new Location(6, 1), new Location(6, 3));
            game.switchTurn();
        }
        return game;
    }

    static void knightCycle(Game game) {
        move(game, new Location(6, 7), new Location(5, 5));
        move(game, new Location(6, 0), new Location(5, 2));
        move(game, new Location(5, 5), new Location(6, 7));
        move(game, new Location(5, 2), new Location(6, 0));
    }

    static void move(Game game, Location from, Location to) {
        game.movePiece(from, to);
        game.switchTurn();
    }

    static GameHistory history(Game game) {
        try {
            Field field = Game.class.getDeclaredField("history");
            field.setAccessible(true);
            return (GameHistory) field.get(game);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    static String currentPosition(Game game) {
        try {
            Field field = GameHistory.class.getDeclaredField("currentPosition");
            field.setAccessible(true);
            return (String) field.get(history(game));
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    // GHR11
    @Test
    public void PositionKey_KingMovedAndReturned_CastlingRightsDiffer() {
        Game game = gameWith(square(4, 7, new King(PieceColor.WHITE)),
                square(0, 7, new Rook(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(6, 0, new Knight(PieceColor.BLACK)));
        final String initial = currentPosition(game);
        move(game, new Location(4, 7), new Location(4, 6));
        move(game, new Location(6, 0), new Location(5, 2));
        move(game, new Location(4, 6), new Location(4, 7));
        move(game, new Location(5, 2), new Location(6, 0));

        assertNotEquals(initial, currentPosition(game));
        assertEquals(1, history(game).getCurrentPositionCount());
    }

    // GHR12
    @Test
    public void PositionKey_RookMovedAndReturned_OneWingLost() {
        Game game = gameWith(square(4, 7, new King(PieceColor.WHITE)),
                square(0, 7, new Rook(PieceColor.WHITE)),
                square(7, 7, new Rook(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(6, 0, new Knight(PieceColor.BLACK)));
        final String initial = currentPosition(game);
        move(game, new Location(0, 7), new Location(0, 6));
        move(game, new Location(6, 0), new Location(5, 2));
        move(game, new Location(0, 6), new Location(0, 7));
        move(game, new Location(5, 2), new Location(6, 0));

        assertNotEquals(initial, currentPosition(game));
        assertFalse(history(game).canCastle(new Location(0, 7)));
        assertTrue(history(game).canCastle(new Location(7, 7)));
    }

    // GHR13
    @Test
    public void CastlingRights_HomeRookCaptured_RightNotRestored() {
        GameHistory history = new GameHistory();
        String before = history.getCastlingRightsKey();
        history.recordMove(new Rook(PieceColor.BLACK),
                new Location(7, 3), new Location(7, 7));

        assertNotEquals(before, history.getCastlingRightsKey());
        assertFalse(history.canCastle(new Location(7, 7)));
    }

}
