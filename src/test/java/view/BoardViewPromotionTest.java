package view;

import controller.BoardController;
import domain.Board;
import domain.Game;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
        GameStatsView stats = new GameStatsView(
                new PlayerNames("Alice", "Bob"), controller, Locale.ENGLISH);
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

    // PPV13
    @Test
    public void PromoteWhitePawn_Queen_RedrawCorrectImage() throws IOException {
        BoardController controller = new BoardController(new Game(whitePromotionBoard()));
        BoardView boardView = new BoardView(controller, () -> { }, color -> PieceType.QUEEN);
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 1);
        clickSquare(boardView, 4, 0);

        assertNull(controller.getBoardSnapshot()[1][4]);
        assertEquals(PieceType.QUEEN, controller.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[0][4].getColor());
        assertRenderedPiece(boardView, new Location(4, 0), "/images/white_queen.png");
    }

    // PPV14
    @Test
    public void PromoteBlackPawn_Knight_RedrawCorrectImage() throws IOException {
        Game game = new Game(blackPromotionBoard());
        game.switchTurn();
        BoardController controller = new BoardController(game);
        BoardView boardView = new BoardView(controller, () -> { }, color -> {
            assertEquals(PieceColor.BLACK, color);
            return PieceType.KNIGHT;
        });
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 6);
        clickSquare(boardView, 4, 7);

        assertNull(controller.getBoardSnapshot()[6][4]);
        assertEquals(PieceType.KNIGHT, controller.getBoardSnapshot()[7][4].getType());
        assertEquals(PieceColor.BLACK, controller.getBoardSnapshot()[7][4].getColor());
        assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
        assertRenderedPiece(boardView, new Location(4, 7), "/images/black_knight.png");
    }

    // PPV15
    @Test
    public void PromoteWhitePawnCapture_Bishop_RedrawAfterCapture() throws IOException {
        Board board = new Board();
        board.movePiece(new Location(4, 6), new Location(4, 1));
        board.movePiece(new Location(0, 0), new Location(5, 0));
        BoardController controller = new BoardController(new Game(board));
        final int occupiedBefore = countPieces(controller.getBoardSnapshot());
        BoardView boardView = new BoardView(controller, () -> { }, color -> PieceType.BISHOP);
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 1);
        clickSquare(boardView, 5, 0);

        assertNull(controller.getBoardSnapshot()[1][4]);
        assertEquals(PieceType.BISHOP, controller.getBoardSnapshot()[0][5].getType());
        assertEquals(PieceColor.WHITE, controller.getBoardSnapshot()[0][5].getColor());
        assertEquals(occupiedBefore - 1, countPieces(controller.getBoardSnapshot()));
        assertRenderedPiece(boardView, new Location(5, 0), "/images/white_bishop.png");
    }

    // PPV18
    @Test
    public void PromotionChooserPending_IgnoreAnotherBoardClick() {
        BoardController controller = new BoardController(new Game(whitePromotionBoard()));
        AtomicInteger prompts = new AtomicInteger();
        AtomicReference<BoardView> viewReference = new AtomicReference<>();
        BoardView boardView = new BoardView(controller, () -> { }, color -> {
            prompts.incrementAndGet();
            assertTrue(controller.isPromotionPending());
            assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
            clickSquare(viewReference.get(), 1, 7);
            assertNull(controller.getSelectedSquare());
            assertEquals(PieceType.PAWN, controller.getBoardSnapshot()[0][4].getType());
            assertTrue(controller.isPromotionPending());
            assertEquals(PieceColor.WHITE, controller.getCurrentTurn());
            return PieceType.ROOK;
        });
        viewReference.set(boardView);
        boardView.setSize(boardView.getPreferredSize());

        clickSquare(boardView, 4, 1);
        clickSquare(boardView, 4, 0);

        assertEquals(1, prompts.get());
        assertEquals(PieceType.ROOK, controller.getBoardSnapshot()[0][4].getType());
        assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
    }

    // PPV4
    @Test
    public void OpenPromotionDialog_WhenPawnIsPending_ShowFourChoices() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        AtomicBoolean opened = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> {
            BoardController controller = new BoardController(new Game(whitePromotionBoard()));
            BoardView boardView = new BoardView(controller, () -> { }, color -> {
                PromotionChooser chooser = new PromotionChooser(Locale.ENGLISH, color);
                Timer timer = new Timer(100, event -> {
                    JDialog dialog = (JDialog) SwingUtilities.getWindowAncestor(chooser);
                    Object[] options = chooser.getOptions();
                    String[] names = {"Queen", "Rook", "Bishop", "Knight"};
                    boolean allChoices = options.length == names.length;
                    for (int i = 0; i < names.length; i++) {
                        JButton button = (JButton) options[i];
                        allChoices &= button.isEnabled() && names[i].equals(button.getText());
                    }
                    opened.set(dialog.isVisible() && controller.isPromotionPending()
                            && allChoices);
                    ((JButton) options[0]).doClick(0);
                });
                timer.setRepeats(false);
                timer.start();
                return chooser.showDialog(null);
            });
            boardView.setSize(boardView.getPreferredSize());
            clickSquare(boardView, 4, 1);
            clickSquare(boardView, 4, 0);
            assertEquals(PieceType.QUEEN, controller.getBoardSnapshot()[0][4].getType());
            assertEquals(PieceColor.BLACK, controller.getCurrentTurn());
        });
        assertTrue(opened.get());
    }

    private Board whitePromotionBoard() {
        Board board = new Board();
        board.movePiece(new Location(4, 0), new Location(5, 2));
        board.movePiece(new Location(4, 6), new Location(4, 1));
        return board;
    }

    private void assertRenderedPiece(BoardView boardView, Location square, String imagePath)
            throws IOException {
        int column = square.getColumn();
        int row = square.getRow();
        int tileSize = boardView.getPreferredSize().width / 8;
        final BufferedImage rendered = render(boardView);
        int referenceRow = row == 0 ? 2 : 3;
        final int referenceX = column * tileSize + 5;
        final int referenceY = referenceRow * tileSize + 5;
        BufferedImage expected = new BufferedImage(tileSize, tileSize,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = expected.createGraphics();
        graphics.setColor(new Color(rendered.getRGB(referenceX, referenceY), true));
        graphics.fillRect(0, 0, tileSize, tileSize);
        graphics.drawImage(referencePiece(imagePath), 0, 0, tileSize, tileSize, null);
        graphics.dispose();

        int[] expectedPixels = expected.getRGB(0, 0, tileSize, tileSize, null, 0, tileSize);
        int[] actualPixels = rendered.getRGB(column * tileSize, row * tileSize,
                tileSize, tileSize, null, 0, tileSize);
        assertArrayEquals(expectedPixels, actualPixels, imagePath);
    }

    private BufferedImage referencePiece(String imagePath) throws IOException {
        Path fixture = Path.of("src", "main", "resources", imagePath.substring(1));
        return ImageIO.read(fixture.toFile());
    }

    private BufferedImage render(BoardView boardView) {
        BufferedImage image = new BufferedImage(boardView.getWidth(), boardView.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        boardView.paint(graphics);
        graphics.dispose();
        return image;
    }

    private Board blackPromotionBoard() {
        Board board = new Board();
        board.movePiece(new Location(4, 7), new Location(5, 5));
        board.movePiece(new Location(4, 1), new Location(4, 6));
        return board;
    }

    private int countPieces(Piece[][] board) {
        int count = 0;
        for (Piece[] row : board) {
            for (Piece piece : row) {
                if (piece != null) {
                    count++;
                }
            }
        }
        return count;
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
