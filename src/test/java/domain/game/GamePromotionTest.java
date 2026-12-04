package domain.game;

import domain.Game;
import domain.Location;
import domain.piece.Bishop;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameOn;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GamePromotionTest {

    // PPG13
    @Test
    public void PromotePawn_WhitePawnToQueen_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Location location = new Location(4, 0);
        Game game = gameOn(snapshot);

        game.promotePawn(location, PieceType.QUEEN);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Queen.class, actual.getClass());
        assertEquals(PieceType.QUEEN, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG14
    @Test
    public void PromotePawn_BlackPawnToQueen_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Location location = new Location(4, 7);
        Game game = gameOn(snapshot);

        game.promotePawn(location, PieceType.QUEEN);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Queen.class, actual.getClass());
        assertEquals(PieceType.QUEEN, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG15
    @Test
    public void PromotePawn_WhitePawnToRook_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Location location = new Location(4, 0);
        Game game = gameOn(snapshot);

        game.promotePawn(location, PieceType.ROOK);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Rook.class, actual.getClass());
        assertEquals(PieceType.ROOK, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG16
    @Test
    public void PromotePawn_BlackPawnToRook_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Location location = new Location(4, 7);
        Game game = gameOn(snapshot);
        game.switchTurn();

        game.promotePawn(location, PieceType.ROOK);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Rook.class, actual.getClass());
        assertEquals(PieceType.ROOK, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    // PPG17
    @Test
    public void PromotePawn_WhitePawnToBishop_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Location location = new Location(4, 0);
        Game game = gameOn(snapshot);

        game.promotePawn(location, PieceType.BISHOP);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Bishop.class, actual.getClass());
        assertEquals(PieceType.BISHOP, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG18
    @Test
    public void PromotePawn_BlackPawnToBishop_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Location location = new Location(4, 7);
        Game game = gameOn(snapshot);
        game.switchTurn();

        game.promotePawn(location, PieceType.BISHOP);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Bishop.class, actual.getClass());
        assertEquals(PieceType.BISHOP, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    // PPG19
    @Test
    public void PromotePawn_WhitePawnToKnight_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[0][4] = new Pawn(PieceColor.WHITE);
        Location location = new Location(4, 0);
        Game game = gameOn(snapshot);

        game.promotePawn(location, PieceType.KNIGHT);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Knight.class, actual.getClass());
        assertEquals(PieceType.KNIGHT, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG20
    @Test
    public void PromotePawn_BlackPawnToKnight_ReplaceWithSameColor() {
        Piece[][] snapshot = new Piece[8][8];
        snapshot[7][4] = new Pawn(PieceColor.BLACK);
        Location location = new Location(4, 7);
        Game game = gameOn(snapshot);
        game.switchTurn();

        game.promotePawn(location, PieceType.KNIGHT);

        Piece actual = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        assertEquals(Knight.class, actual.getClass());
        assertEquals(PieceType.KNIGHT, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    // PPG21
    @Test
    public void PromotePawn_KingChoice_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Pawn pawn = new Pawn(PieceColor.WHITE);
        snapshot[0][4] = pawn;
        Game game = gameOn(snapshot);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.KING)
        );

        assertEquals(PieceType.PAWN, game.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG22
    @Test
    public void PromotePawn_PawnChoice_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Pawn pawn = new Pawn(PieceColor.WHITE);
        snapshot[0][4] = pawn;
        Game game = gameOn(snapshot);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.PAWN)
        );

        assertEquals(PieceType.PAWN, game.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG23
    @Test
    public void PromotePawn_EmptySquare_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Game game = gameOn(snapshot);

        assertThrows(
                IllegalStateException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.QUEEN)
        );

        assertNull(game.getBoardSnapshot()[0][4]);
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG24
    @Test
    public void PromotePawn_NonPawn_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Rook rook = new Rook(PieceColor.WHITE);
        snapshot[0][4] = rook;
        Game game = gameOn(snapshot);

        assertThrows(
                IllegalStateException.class,
                () -> game.promotePawn(new Location(4, 0), PieceType.QUEEN)
        );

        assertEquals(PieceType.ROOK, game.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    // PPG25
    @Test
    public void PromotePawn_PawnBeforeLastRank_RejectWithoutMutation() {
        Piece[][] snapshot = new Piece[8][8];
        Pawn pawn = new Pawn(PieceColor.WHITE);
        snapshot[1][4] = pawn;
        Game game = gameOn(snapshot);

        assertThrows(
                IllegalStateException.class,
                () -> game.promotePawn(new Location(4, 1), PieceType.QUEEN)
        );

        assertEquals(PieceType.PAWN, game.getBoardSnapshot()[1][4].getType());
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }
}
