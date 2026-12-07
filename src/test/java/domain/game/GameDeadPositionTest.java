package domain.game;

import domain.Game;
import domain.piece.King;
import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameWith;
import static domain.game.GameHelpers.square;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameDeadPositionTest {

    @Test
    public void IsDeadPosition_KingVersusKing_ReturnTrue() {
        Game game = gameWith(
                square(7, 7, new King(PieceColor.WHITE)),
                square(0, 0, new King(PieceColor.BLACK))
        );

        boolean expected = true;
        boolean actual = game.isDeadPosition();

        assertEquals(expected, actual);
    }
}
