package domain.game;

import domain.Game;
import domain.GameResult;
import domain.Location;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameOnStandardBoard;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameSeventyFiveMoveTest {
    private static final Location[][] KNIGHT_SHUFFLE = {
            {new Location(6, 7), new Location(5, 5)},
            {new Location(6, 0), new Location(5, 2)},
            {new Location(5, 5), new Location(6, 7)},
            {new Location(5, 2), new Location(6, 0)}
    };

    @Test
    public void GetResult_150QuietHalfMoves_ReturnDrawSeventyFiveMoves() {
        Game game = gameOnStandardBoard();
        playQuietMoves(game, 150);

        GameResult expected = GameResult.DRAW_SEVENTY_FIVE_MOVES;
        GameResult actual = game.getResult();

        assertEquals(expected, actual);
    }

    private static void playQuietMoves(Game game, int count) {
        for (int move = 0; move < count; move++) {
            Location[] knightMove = KNIGHT_SHUFFLE[move % KNIGHT_SHUFFLE.length];
            game.movePiece(knightMove[0], knightMove[1]);
        }
    }
}
