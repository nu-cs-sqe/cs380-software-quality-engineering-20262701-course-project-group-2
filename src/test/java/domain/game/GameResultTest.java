package domain.game;

import domain.Game;
import domain.GameResult;
import org.junit.jupiter.api.Test;

import static domain.game.GameHelpers.gameOnStandardBoard;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameResultTest {

    @Test
    public void GetResult_NewGame_ReturnInProgress() {
        Game game = gameOnStandardBoard();

        GameResult expected = GameResult.IN_PROGRESS;
        GameResult actual = game.getResult();

        assertEquals(expected, actual);
    }
}
