package view;

import controller.BoardController;
import domain.Board;
import domain.Game;
import domain.Location;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class BoardViewCheckTest {

    @Test
    public void Render_WhiteKingInCheck_ShowGlowAndClearWhenSafe() {
        Board board = new Board();
        board.movePiece(new Location(4, 6), new Location(4, 4));
        BoardView view = new BoardView(new BoardController(new Game(board)));
        view.setSize(view.getPreferredSize());
        int before = pixelAtKingCorner(view, 4, 7);

        board.movePiece(new Location(0, 0), new Location(4, 5));
        int duringCheck = pixelAtKingCorner(view, 4, 7);

        board.movePiece(new Location(4, 5), new Location(0, 5));
        int after = pixelAtKingCorner(view, 4, 7);

        assertNotEquals(before, duringCheck);
        assertEquals(before, after);
    }

    @Test
    public void Render_BlackKingInCheck_ShowGlowOnlyOnBlackKing() {
        Board board = new Board();
        board.movePiece(new Location(4, 1), new Location(4, 3));
        Game game = new Game(board);
        game.switchTurn();
        BoardView view = new BoardView(new BoardController(game));
        view.setSize(view.getPreferredSize());
        int blackKingBefore = pixelAtKingCorner(view, 4, 0);
        int whiteKingBefore = pixelAtKingCorner(view, 4, 7);

        board.movePiece(new Location(0, 7), new Location(4, 2));

        assertNotEquals(blackKingBefore, pixelAtKingCorner(view, 4, 0));
        assertEquals(whiteKingBefore, pixelAtKingCorner(view, 4, 7));
    }

    private int pixelAtKingCorner(BoardView view, int column, int row) {
        BufferedImage image = new BufferedImage(
                view.getWidth(), view.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            view.paint(graphics);
        } finally {
            graphics.dispose();
        }
        int size = view.getPreferredSize().width / 8;
        return image.getRGB(column * size + 12, row * size + 12);
    }
}
