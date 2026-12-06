package controller;

import domain.Game;
import domain.GameResult;
import org.junit.jupiter.api.Test;

import static org.easymock.EasyMock.createMock;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoardControllerResultTest {

    @Test
    public void GetResult_GameReportsBlackWins_ReturnBlackWins() {
        Game game = createMock(Game.class);
        expect(game.getResult()).andReturn(GameResult.BLACK_WINS);
        replay(game);
        BoardController controller = new BoardController(game);

        GameResult expected = GameResult.BLACK_WINS;
        GameResult actual = controller.getResult();

        assertEquals(expected, actual);
        verify(game);
    }
}
