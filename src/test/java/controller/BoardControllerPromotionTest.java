package controller;

import domain.Game;
import domain.piece.Piece;
import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

public class BoardControllerPromotionTest {

    // PPC1
    @Test
    public void IsPromotionPending_NewController_ReturnFalse() {
        Game game = new Game();
        final Piece[][] before = game.getBoardSnapshot();
        BoardController controller = new BoardController(game);

        boolean actual = controller.isPromotionPending();

        assertFalse(actual);
        assertBoardUnchanged(before, controller.getBoardSnapshot());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
    }

    private void assertBoardUnchanged(Piece[][] expected, Piece[][] actual) {
        for (int row = 0; row < expected.length; row++) {
            for (int column = 0; column < expected[row].length; column++) {
                Piece expectedPiece = expected[row][column];
                Piece actualPiece = actual[row][column];
                if (expectedPiece == null) {
                    assertNull(actualPiece);
                } else {
                    assertEquals(expectedPiece.getType(), actualPiece.getType());
                    assertEquals(expectedPiece.getColor(), actualPiece.getColor());
                }
            }
        }
    }
}