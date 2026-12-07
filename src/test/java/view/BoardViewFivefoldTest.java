package view;

import controller.BoardController;
import domain.Game;
import domain.GameResult;
import domain.piece.PieceType;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class BoardViewFivefoldTest {

    // CFR2
    @Test
    public void MouseClicked_FifthPositionTriggersDraw_StopsAdditionalMoves() {
        Game game = new Game();
        BoardController controller = new BoardController(game);
        List<GameResult> reported = new ArrayList<>();
        BoardView view = new BoardView(controller, () -> { },
                color -> PieceType.QUEEN, reported::add);
        view.setSize(view.getPreferredSize());

        for (int i = 0; i < 4; i++) {
            clickMove(view, 6, 7, 5, 5);
            clickMove(view, 6, 0, 5, 2);
            clickMove(view, 5, 5, 6, 7);
            clickMove(view, 5, 2, 6, 0);
        }
        assertEquals(GameResult.DRAW_FIVEFOLD_REPETITION, controller.getResult());
        assertEquals(List.of(GameResult.DRAW_FIVEFOLD_REPETITION), reported);
        clickMove(view, 1, 7, 2, 5);
        assertEquals(List.of(GameResult.DRAW_FIVEFOLD_REPETITION), reported);
        assertNull(controller.getBoardSnapshot()[5][2]);
    }

    private static void clickMove(BoardView view, int fromColumn, int fromRow,
                                  int toColumn, int toRow) {
        click(view, fromColumn, fromRow);
        click(view, toColumn, toRow);
    }

    private static void click(BoardView view, int column, int row) {
        int tileSize = view.getPreferredSize().width / 8;
        MouseEvent event = new MouseEvent(view, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, column * tileSize + tileSize / 2,
                row * tileSize + tileSize / 2, 1, false);
        for (MouseListener listener : view.getMouseListeners()) {
            listener.mouseClicked(event);
        }
    }
}
