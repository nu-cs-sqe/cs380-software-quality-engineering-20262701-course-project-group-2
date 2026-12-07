package controller;

import domain.Game;
import domain.GameResult;
import org.junit.jupiter.api.Test;

import static org.easymock.EasyMock.createMock;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoardControllerFivefoldTest {

    // CFR1
    @Test
    public void GetResult_GameReportsFivefoldDraw_ReturnDraw() {
        Game game = createMock(Game.class);
        expect(game.getResult()).andReturn(GameResult.DRAW_FIVEFOLD_REPETITION);
        replay(game);
        BoardController controller = new BoardController(game);
        assertEquals(GameResult.DRAW_FIVEFOLD_REPETITION, controller.getResult());
        verify(game);
    }
}
