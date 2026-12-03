package domain.game;

import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.*;
import org.easymock.Capture;
import org.junit.jupiter.api.Test;

import static org.easymock.EasyMock.capture;
import static org.easymock.EasyMock.createMock;
import static org.easymock.EasyMock.eq;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.expectLastCall;
import static org.easymock.EasyMock.newCapture;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.*;

public class GamePromotionTest {

    // PPG13
    @Test
    public void PromotePawn_WhitePawnToQueen_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 0);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);

        game.promotePawn(location, PieceType.QUEEN);

        Piece actual = replacement.getValue();
        assertEquals(Queen.class, actual.getClass());
        assertEquals(PieceType.QUEEN, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG14
    @Test
    public void PromotePawn_BlackPawnToQueen_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 7);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);

        game.promotePawn(location, PieceType.QUEEN);

        Piece actual = replacement.getValue();
        assertEquals(Queen.class, actual.getClass());
        assertEquals(PieceType.QUEEN, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG15
    @Test
    public void PromotePawn_WhitePawnToRook_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 0);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);

        game.promotePawn(location, PieceType.ROOK);

        Piece actual = replacement.getValue();
        assertEquals(Rook.class, actual.getClass());
        assertEquals(PieceType.ROOK, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG16
    @Test
    public void PromotePawn_BlackPawnToRook_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 7);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);
        game.switchTurn();

        game.promotePawn(location, PieceType.ROOK);

        Piece actual = replacement.getValue();
        assertEquals(Rook.class, actual.getClass());
        assertEquals(PieceType.ROOK, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        verify(board);
    }

    // PPG17
    @Test
    public void PromotePawn_WhitePawnToBishop_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 0);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);

        game.promotePawn(location, PieceType.BISHOP);

        Piece actual = replacement.getValue();
        assertEquals(Bishop.class, actual.getClass());
        assertEquals(PieceType.BISHOP, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG18
    @Test
    public void PromotePawn_BlackPawnToBishop_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 7);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);
        game.switchTurn();

        game.promotePawn(location, PieceType.BISHOP);

        Piece actual = replacement.getValue();
        assertEquals(Bishop.class, actual.getClass());
        assertEquals(PieceType.BISHOP, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        verify(board);
    }

    // PPG19
    @Test
    public void PromotePawn_WhitePawnToKnight_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 0);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);

        game.promotePawn(location, PieceType.KNIGHT);

        Piece actual = replacement.getValue();
        assertEquals(Knight.class, actual.getClass());
        assertEquals(PieceType.KNIGHT, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG20
    @Test
    public void PromotePawn_BlackPawnToKnight_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        Location location = new Location(4, 7);
        Capture<Piece> replacement = newCapture();
        board.replacePiece(eq(location), capture(replacement));
        expectLastCall().once();
        replay(board);
        Game game = new Game(board);
        game.switchTurn();

        game.promotePawn(location, PieceType.KNIGHT);

        Piece actual = replacement.getValue();
        assertEquals(Knight.class, actual.getClass());
        assertEquals(PieceType.KNIGHT, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        verify(board);
    }

    // PPG21
    @Test
    public void PromotePawn_KingChoice_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Pawn pawn = new Pawn(PieceColor.WHITE);
        snapshot[0][4] = pawn;
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        replay(board);
        Game game = new Game(board);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.KING)
        );

        assertSame(pawn, snapshot[0][4]);
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG22
    @Test
    public void PromotePawn_PawnChoice_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Pawn pawn = new Pawn(PieceColor.WHITE);
        snapshot[0][4] = pawn;
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        replay(board);
        Game game = new Game(board);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.PAWN)
        );

        assertSame(pawn, snapshot[0][4]);
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG23
    @Test
    public void PromotePawn_EmptySquare_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        replay(board);
        Game game = new Game(board);

        assertThrows(
                IllegalStateException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.QUEEN)
        );

        assertNull(snapshot[0][4]);
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG24
    @Test
    public void PromotePawn_NonPawn_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Rook rook = new Rook(PieceColor.WHITE);
        snapshot[0][4] = rook;
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        replay(board);
        Game game = new Game(board);

        assertThrows(
                IllegalStateException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.QUEEN)
        );

        assertSame(rook, snapshot[0][4]);
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }

    // PPG25
    @Test
    public void PromotePawn_PawnBeforeLastRank_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Pawn pawn = new Pawn(PieceColor.WHITE);
        snapshot[1][4] = pawn;
        Board board = createMock(Board.class);
        expect(board.getSnapshot()).andReturn(snapshot).anyTimes();
        replay(board);
        Game game = new Game(board);

        assertThrows(
                IllegalStateException.class,
                () -> game.promotePawn(new Location(4, 1), PieceType.QUEEN)
        );

        assertSame(pawn, snapshot[1][4]);
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        verify(board);
    }
}
