package domain.game;

import domain.Game;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GameCheckTest {

    // IC1
    @Test
    public void IsInCheck_BishopAttacksKing_ReturnTrue() {
        Game game = gameWith(
                square(2, 0, new King(PieceColor.BLACK)),
                square(5, 3, new Bishop(PieceColor.WHITE))
        );

        boolean expected = true;
        boolean actual = game.isInCheck(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // IC2
    @Test
    public void IsInCheck_PawnBlocksBishop_ReturnFalse() {
        Game game = gameWith(
                square(2, 0, new King(PieceColor.BLACK)),
                square(5, 3, new Bishop(PieceColor.WHITE)),
                square(3, 1, new Pawn(PieceColor.BLACK))
        );

        boolean expected = false;
        boolean actual = game.isInCheck(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // IC3
    @Test
    public void IsInCheck_OwnPawnBlocksRook_ReturnFalse() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 7, new Rook(PieceColor.WHITE)),
                square(4, 4, new Pawn(PieceColor.WHITE))
        );

        boolean expected = false;
        boolean actual = game.isInCheck(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // IC4
    @Test
    public void IsInCheck_BlackPawnAttacksWhiteKing_ReturnTrue() {
        Game game = gameWith(
                square(4, 6, new King(PieceColor.WHITE)),
                square(3, 5, new Pawn(PieceColor.BLACK))
        );

        boolean expected = true;
        boolean actual = game.isInCheck(PieceColor.WHITE);

        assertEquals(expected, actual);
    }

    // IC5
    @Test
    public void IsInCheck_OpponentKingAttacked_QueryColorSafe_ReturnFalse() {
        Game game = gameWith(
                square(0, 0, new King(PieceColor.BLACK)),
                square(4, 0, new King(PieceColor.WHITE)),
                square(4, 7, new Rook(PieceColor.BLACK))
        );

        boolean expected = false;
        boolean actual = game.isInCheck(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // IC6
    @Test
    public void IsInCheck_KnightOnSameFile_ReturnFalse() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 5, new Knight(PieceColor.WHITE))
        );

        boolean expected = false;
        boolean actual = game.isInCheck(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // IC7
    @Test
    public void IsInCheck_NoKingOnBoard_ThrowIllegalStateException() {
        Game game = gameWith(
                square(4, 0, new Rook(PieceColor.WHITE))
        );

        assertThrows(
                IllegalStateException.class,
                () -> game.isInCheck(PieceColor.BLACK)
        );
    }

    // CM1
    @Test
    public void IsCheckmate_BackRankMate_ReturnTrue() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(3, 1, new Pawn(PieceColor.BLACK)),
                square(4, 1, new Pawn(PieceColor.BLACK)),
                square(5, 1, new Pawn(PieceColor.BLACK)),
                square(7, 0, new Rook(PieceColor.WHITE)),
                square(7, 7, new King(PieceColor.WHITE))
        );

        boolean expected = true;
        boolean actual = game.isCheckmate(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // CM2
    @Test
    public void IsCheckmate_Stalemate_ReturnFalse() {
        Game game = gameWith(
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 1, new King(PieceColor.WHITE)),
                square(1, 2, new Queen(PieceColor.WHITE))
        );

        boolean expected = false;
        boolean actual = game.isCheckmate(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // CM3
    @Test
    public void IsCheckmate_KingHasEscape_ReturnFalse() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(4, 5, new Rook(PieceColor.WHITE)),
                square(5, 3, new Knight(PieceColor.BLACK))
        );

        boolean expected = false;
        boolean actual = game.isCheckmate(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // CM4
    @Test
    public void IsCheckmate_CheckCanBeBlocked_ReturnFalse() {
        Game game = gameWith(
                square(0, 0, new King(PieceColor.BLACK)),
                square(1, 0, new Rook(PieceColor.BLACK)),
                square(1, 4, new Rook(PieceColor.BLACK)),
                square(0, 1, new Bishop(PieceColor.BLACK)),
                square(3, 3, new Bishop(PieceColor.WHITE))
        );

        boolean expected = false;
        boolean actual = game.isCheckmate(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    // CM5
    @Test
    public void IsCheckmate_KingBoxedIn_ReturnTrue() {
        Game game = gameWith(
                square(0, 0, new King(PieceColor.BLACK)),
                square(0, 1, new Rook(PieceColor.BLACK)),
                square(1, 0, new Bishop(PieceColor.BLACK)),
                square(1, 1, new Knight(PieceColor.BLACK)),
                square(1, 2, new Knight(PieceColor.WHITE))
        );

        boolean expected = true;
        boolean actual = game.isCheckmate(PieceColor.BLACK);

        assertEquals(expected, actual);
    }
}
