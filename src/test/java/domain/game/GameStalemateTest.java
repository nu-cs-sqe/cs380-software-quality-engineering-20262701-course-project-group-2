package domain.game;

import domain.Game;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameOnStandardBoard;
import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameStalemateTest {

    @Test
    public void IsStalemate_BlackKingCornered_ReturnTrue() {
        Game game = gameWith(
                square(0, 0, new King(PieceColor.BLACK)),
                square(2, 1, new King(PieceColor.WHITE)),
                square(1, 2, new Queen(PieceColor.WHITE))
        );

        boolean expected = true;
        boolean actual = game.isStalemate(PieceColor.BLACK);

        assertEquals(expected, actual);
    }

    @Test
    public void IsStalemate_StandardStart_ReturnFalse() {
        Game game = gameOnStandardBoard();

        boolean expected = false;
        boolean actual = game.isStalemate(PieceColor.WHITE);

        assertEquals(expected, actual);
    }

    @Test
    public void IsStalemate_BlackCheckmated_ReturnFalse() {
        Game game = gameWith(
                square(4, 0, new King(PieceColor.BLACK)),
                square(3, 1, new Pawn(PieceColor.BLACK)),
                square(4, 1, new Pawn(PieceColor.BLACK)),
                square(5, 1, new Pawn(PieceColor.BLACK)),
                square(7, 0, new Rook(PieceColor.WHITE)),
                square(7, 7, new King(PieceColor.WHITE))
        );

        boolean expected = false;
        boolean actual = game.isStalemate(PieceColor.BLACK);

        assertEquals(expected, actual);
    }
}
