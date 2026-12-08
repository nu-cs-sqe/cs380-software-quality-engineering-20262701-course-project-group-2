package domain.game;

import domain.Game;
import domain.Location;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GamePlayableMovesTest {

    // PM1
    @Test
    public void GetPlayableMoves_PawnBlockingCheck_ReturnEmpty() {
        Game game = gameWith(
                square(2, 0, new King(PieceColor.BLACK)),
                square(5, 3, new Bishop(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );

        Set<Location> expected = Set.of();
        Set<Location> actual = game.getPlayableMoves(
                Set.of(new Location(3, 2), new Location(3, 3)),
                new Location(3, 1)
        );

        assertEquals(expected, actual);
    }

    // PM2
    @Test
    public void GetPlayableMoves_BishopBlockingCheck_ReturnMultipleAllowableMoves() {
        Game game = gameWith(
                square(2, 0, new King(PieceColor.BLACK)),
                square(5, 3, new Bishop(PieceColor.WHITE)),
                square(3, 1, new Bishop(PieceColor.BLACK))
        );

        Set<Location> expected = Set.of(
                new Location(4, 2),
                new Location(5, 3)
        );
        Set<Location> actual = game.getPlayableMoves(
                Set.of(
                        new Location(4, 2),
                        new Location(5, 3),
                        new Location(6, 4)
                ),
                new Location(3, 1)
        );

        assertEquals(expected, actual);
    }

    // PM3
    @Test
    public void GetPlayableMoves_KingInRookCheck_FilterMovesStayingOnFile() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 7, new Rook(PieceColor.WHITE))
        );

        Set<Location> expected = Set.of(
                new Location(3, 0),
                new Location(3, 1),
                new Location(5, 0),
                new Location(5, 1)
        );
        Set<Location> actual = game.getPlayableMoves(
                Set.of(
                        new Location(3, 0),
                        new Location(5, 0),
                        new Location(3, 1),
                        new Location(4, 1),
                        new Location(5, 1)
                ),
                new Location(4, 0)
        );

        assertEquals(expected, actual);
    }

    // PM4
    @Test
    public void GetPlayableMoves_KingAdjacentToRook_KeepCapture() {
        Game game = gameWith(
                square(4, 1, new King(PieceColor.BLACK)),
                square(4, 2, new Rook(PieceColor.WHITE))
        );

        Set<Location> expected = Set.of(
                new Location(3, 0),
                new Location(3, 1),
                new Location(4, 2),
                new Location(5, 0),
                new Location(5, 1)
        );
        Set<Location> actual = game.getPlayableMoves(
                Set.of(
                        new Location(3, 0),
                        new Location(4, 0),
                        new Location(5, 0),
                        new Location(3, 1),
                        new Location(5, 1),
                        new Location(3, 2),
                        new Location(4, 2),
                        new Location(5, 2)
                ),
                new Location(4, 1)
        );

        assertEquals(expected, actual);
    }

    // PM5
    @Test
    public void GetPlayableMoves_KingCaptureDefendedRook_FilterCapture() {
        Game game = gameWith(
                square(4, 1, new King(PieceColor.BLACK)),
                square(4, 2, new Rook(PieceColor.WHITE)),
                square(6, 4, new Bishop(PieceColor.WHITE))
        );

        Set<Location> expected = Set.of(
                new Location(3, 0),
                new Location(3, 1),
                new Location(5, 0),
                new Location(5, 1)
        );
        Set<Location> actual = game.getPlayableMoves(
                Set.of(
                        new Location(3, 0),
                        new Location(4, 0),
                        new Location(5, 0),
                        new Location(3, 1),
                        new Location(5, 1),
                        new Location(3, 2),
                        new Location(4, 2),
                        new Location(5, 2)
                ),
                new Location(4, 1)
        );

        assertEquals(expected, actual);
    }

    // PM6
    @Test
    public void GetPlayableMoves_KnightBlockingCheck_ReturnBlockAndCapture() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 7, new Rook(PieceColor.WHITE)),
                square(5, 5, new Knight(PieceColor.BLACK))
        );

        Set<Location> expected = Set.of(
                new Location(4, 3),
                new Location(4, 7)
        );
        Set<Location> actual = game.getPlayableMoves(
                Set.of(
                        new Location(4, 3),
                        new Location(6, 3),
                        new Location(3, 4),
                        new Location(7, 4),
                        new Location(3, 6),
                        new Location(7, 6),
                        new Location(4, 7),
                        new Location(6, 7)
                ),
                new Location(5, 5)
        );

        assertEquals(expected, actual);
    }

    // PM7
    @Test
    public void GetPlayableMoves_NotInCheck_ReturnAllMoves() {
        Game game = gameWith(
                square(4, 7, new King(PieceColor.WHITE)),
                square(4, 0, new King(PieceColor.BLACK)),
                square(0, 0, new Knight(PieceColor.WHITE))
        );

        Set<Location> input = Set.of(
                new Location(1, 2),
                new Location(2, 1)
        );
        Set<Location> actual = game.getPlayableMoves(input, new Location(0, 0));

        assertEquals(input, actual);
    }

    // PM8
    @Test
    public void GetPlayableMoves_PawnCaptureOpposingKing_ExcludeKingSquare() {
        Game game = gameWith(
                square(4, 1, new Pawn(PieceColor.WHITE)),
                square(4, 7, new King(PieceColor.WHITE)),
                square(5, 0, new King(PieceColor.BLACK))
        );
        Location from = new Location(4, 1);
        Location forward = new Location(4, 0);
        Location kingSquare = new Location(5, 0);

        assertFalse(game.getLegalMoves(from).contains(kingSquare));
        assertEquals(Set.of(forward), game.getPlayableMoves(Set.of(forward, kingSquare), from));
        assertThrows(IllegalArgumentException.class, () -> game.movePiece(from, kingSquare));
        assertEquals(PieceType.KING, game.getBoardSnapshot()[0][5].getType());
    }

    // PPG33
    @Test
    public void GetPlayableMoves_PromotionWouldExposeKing_ExcludeDestination() {
        Game game = gameWith(
                square(0, 1, new King(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.WHITE)),
                square(7, 1, new Rook(PieceColor.BLACK)),
                square(7, 7, new King(PieceColor.BLACK))
        );
        assertFalse(game.isInCheck(PieceColor.WHITE));
        Location from = new Location(3, 1);
        Set<Location> legalMoves = game.getLegalMoves(from);
        assertEquals(Set.of(new Location(3, 0)), legalMoves);

        Set<Location> actual = game.getPlayableMoves(legalMoves, from);

        assertEquals(Set.of(), actual);
    }

    // PPG34
    @Test
    public void GetPlayableMoves_PromotionBlocksCheck_IncludeDestination() {
        Game game = gameWith(
                square(0, 0, new King(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.WHITE)),
                square(7, 0, new Rook(PieceColor.BLACK)),
                square(7, 7, new King(PieceColor.BLACK))
        );
        assertTrue(game.isInCheck(PieceColor.WHITE));
        Location from = new Location(3, 1);
        Set<Location> expected = Set.of(new Location(3, 0));
        Set<Location> legalMoves = game.getLegalMoves(from);
        assertEquals(expected, legalMoves);

        Set<Location> actual = game.getPlayableMoves(legalMoves, from);

        assertEquals(expected, actual);
    }
}
