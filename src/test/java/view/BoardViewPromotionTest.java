package view;

import controller.BoardController;
import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardViewPromotionTest {

    // PPV5, PPV9
    @Test
    public void PromoteWhitePawn_MoveBeforeChooserAndCompleteQueen() {
        BoardController controller = new BoardController(new Game(whitePromotionBoard()));
        AtomicInteger prompts = new AtomicInteger();
        BoardView boardView = new BoardView(controller, () -> { }, color -> {
            prompts.incrementAndGet();
            assertEquals(PieceColor.WHITE, color);
            assertTrue(controller.isPromotionPending());
            assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
            Piece[][] pending = controller.getBoardSnapshot();
            assertNull(pending[1][4]);
            assertEquals(PieceType.PAWN, pending[0][4].getType());
            return PieceType.QUEEN;
        });
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 1);
        clickSquare(boardView, 4, 0);

        assertEquals(1, prompts.get());
        assertEquals(PieceType.QUEEN, controller.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[0][4].getColor());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
    }

    // PPV10, PPV8
    @Test
    public void CompletePromotion_UpdateTurnIndicatorExactlyOnce() {
        BoardController controller = new BoardController(new Game(whitePromotionBoard()));
        GameStatsView stats = new GameStatsView("Alice", "Bob", controller, Locale.ENGLISH);
        AtomicInteger refreshes = new AtomicInteger();
        BoardView boardView = new BoardView(controller, () -> {
            refreshes.incrementAndGet();
            stats.refreshCurrentPlayer();
        }, color -> {
            assertEquals("Alice (White)", stats.getCurrentPlayerText());
            assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
            return PieceType.KNIGHT;
        });
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 1);
        assertEquals(0, refreshes.get());
        clickSquare(boardView, 4, 0);

        assertEquals(PieceType.KNIGHT, controller.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[0][4].getColor());
        assertEquals("Bob (Black)", stats.getCurrentPlayerText());
        assertEquals(1, refreshes.get());
    }

    // PPV16
    @Test
    public void OrdinaryPawnMove_DoesNotRequestPromotionChoice() {
        BoardController controller = new BoardController(new Game());
        AtomicInteger prompts = new AtomicInteger();
        BoardView boardView = new BoardView(controller, () -> { }, color -> {
            prompts.incrementAndGet();
            return PieceType.QUEEN;
        });
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 6);
        clickSquare(boardView, 4, 5);

        assertEquals(0, prompts.get());
        assertEquals(PieceType.PAWN, controller.getBoardSnapshot()[5][4].getType());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
    }

    // PPV6
    @Test
    public void PromoteWhitePawn_ChooseRook_ReplacePawn() {
        BoardController controller = new BoardController(new Game(whitePromotionBoard()));
        AtomicInteger prompts = new AtomicInteger();
        BoardView boardView = new BoardView(controller, () -> { }, color -> {
            prompts.incrementAndGet();
            assertEquals(PieceColor.WHITE, color);
            assertTrue(controller.isPromotionPending());
            return PieceType.ROOK;
        });
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 1);
        clickSquare(boardView, 4, 0);

        assertEquals(1, prompts.get());
        assertNull(controller.getBoardSnapshot()[1][4]);
        assertEquals(PieceType.ROOK, controller.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[0][4].getColor());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
    }

    // PPV7
    @Test
    public void PromoteWhitePawn_ChooseBishop_ReplacePawn() {
        BoardController controller = new BoardController(new Game(whitePromotionBoard()));
        AtomicInteger prompts = new AtomicInteger();
        BoardView boardView = new BoardView(controller, () -> { }, color -> {
            prompts.incrementAndGet();
            assertEquals(PieceColor.WHITE, color);
            assertTrue(controller.isPromotionPending());
            return PieceType.BISHOP;
        });
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 1);
        clickSquare(boardView, 4, 0);

        assertEquals(1, prompts.get());
        assertNull(controller.getBoardSnapshot()[1][4]);
        assertEquals(PieceType.BISHOP, controller.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[0][4].getColor());
        assertFalse(controller.isPromotionPending());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
    }

    private Board whitePromotionBoard() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        return board;
    }

    private void clickSquare(BoardView boardView, int column, int row) {
        int tileSize = boardView.getPreferredSize().width / 8;
        MouseEvent click = new MouseEvent(boardView, MouseEvent.MOUSE_CLICKED,
                System.currentTimeMillis(), 0, column * tileSize + tileSize / 2,
                row * tileSize + tileSize / 2, 1, false);
        for (MouseListener listener : boardView.getMouseListeners()) {
            listener.mouseClicked(click);
        }
    }
}
