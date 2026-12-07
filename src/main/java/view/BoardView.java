package view;

import controller.BoardController;
import domain.GameMode;
import domain.GameResult;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;

public final class BoardView extends JPanel {
    private static final int BOARD_SIZE = 8;
    private static final int TILE_SIZE = 100;
    private static final Color LIGHT_SQUARE_COLOR = new Color(240, 217, 181);
    private static final Color DARK_SQUARE_COLOR = new Color(181, 136, 99);
    private static final Color SELECTED_SQUARE_COLOR = new Color(164, 149, 195);
    private static final Color MOVE_INDICATOR_COLOR = new Color(128, 0, 128);
    private static final int MOVE_INDICATOR_DIAMETER = TILE_SIZE / 4;
    private static final int MOVE_INDICATOR_OFFSET = (TILE_SIZE - MOVE_INDICATOR_DIAMETER) / 2;
    private static final Color CHECK_GLOW_COLOR = new Color(235, 45, 55);
    private static final Color CHECK_GLOW_TRANSPARENT_COLOR = new Color(235, 45, 55, 0);
    private static final int CHECK_PULSE_DELAY = 50;
    private static final float MIN_CHECK_ALPHA = 0.35f;
    private static final float MAX_CHECK_ALPHA = 0.85f;
    private static final float CHECK_ALPHA_STEP = 0.025f;
    private static final float CHECK_GLOW_FADE_START = 0.65f;
    private static final float CHECK_GLOW_RADIUS_SCALE = 0.7f;
    private static final int CENTER_MIN = BOARD_SIZE / 2 - 1;
    private static final int CENTER_MAX = BOARD_SIZE / 2;
    private static final float CROWN_OPACITY = 0.32f;
    private static final Color CROWN_COLOR = new Color(96, 56, 130);
    private static final int[] CROWN_X = {28, 18, 34, 50, 66, 82, 72, 69, 31};
    private static final int[] CROWN_Y = {70, 33, 46, 24, 46, 33, 70, 76, 76};

    private final Map<PieceType, Image> whitePieceImages = new HashMap<>();
    private final Map<PieceType, Image> blackPieceImages = new HashMap<>();
    private final BoardController boardController;
    private final GameMode gameMode;
    private final Runnable turnChangedHandler;
    private final Function<PieceColor, PieceType> promotionChooser;
    private final Consumer<GameResult> gameOverHandler;
    private final Timer checkPulseTimer;
    private float checkAlpha = MIN_CHECK_ALPHA;
    private float checkAlphaStep = CHECK_ALPHA_STEP;

    public BoardView(BoardController boardController) {
        this(boardController, () -> {
        });
    }

    BoardView(BoardController boardController, Runnable turnChangedHandler) {
        this(boardController, turnChangedHandler,
                color -> new PromotionChooser(Locale.ENGLISH, color).showDialog(null));
    }

    BoardView(BoardController boardController, Runnable turnChangedHandler,
              Function<PieceColor, PieceType> promotionChooser) {
        this(boardController, turnChangedHandler, promotionChooser, result -> { });
    }

    BoardView(BoardController boardController, Runnable turnChangedHandler,
              Function<PieceColor, PieceType> promotionChooser,
              Consumer<GameResult> gameOverHandler) {
        this(boardController, turnChangedHandler, promotionChooser, gameOverHandler,
                GameMode.CLASSIC);
    }

    BoardView(BoardController boardController, Runnable turnChangedHandler,
              Function<PieceColor, PieceType> promotionChooser,
              Consumer<GameResult> gameOverHandler, GameMode gameMode) {
        this.boardController = boardController;
        this.gameMode = gameMode;
        this.turnChangedHandler = turnChangedHandler;
        this.promotionChooser = promotionChooser;
        this.gameOverHandler = gameOverHandler;
        checkPulseTimer = new Timer(CHECK_PULSE_DELAY, event -> pulseCheckGlow());
        setPreferredSize(
                new Dimension(BOARD_SIZE * TILE_SIZE, BOARD_SIZE * TILE_SIZE)
        );
        loadPieceImages();
        addMouseListener(new BoardMouseListener());
    }

    @Override
    public void addNotify() {
        super.addNotify();
        updateCheckPulse();
    }

    @Override
    public void removeNotify() {
        checkPulseTimer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        drawBoard(graphics);
        drawHillCrowns(graphics);
        drawSelectedSquare(graphics);
        drawCheckGlow(graphics);
        drawPieces(graphics);
        drawMoveIndicators(graphics);
    }

    private void drawCheckGlow(Graphics graphics) {
        Location checkedKing = boardController.getCheckedKingLocation();
        if (checkedKing == null) {
            return;
        }

        int x = checkedKing.getColumn() * TILE_SIZE;
        int y = checkedKing.getRow() * TILE_SIZE;
        Graphics2D glow = (Graphics2D) graphics.create();
        try {
            glow.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, checkAlpha));
            glow.setPaint(new RadialGradientPaint(
                    x + TILE_SIZE / 2.0f, y + TILE_SIZE / 2.0f, TILE_SIZE * CHECK_GLOW_RADIUS_SCALE,
                    new float[] {0.0f, CHECK_GLOW_FADE_START, 1.0f},
                    new Color[] {CHECK_GLOW_COLOR, CHECK_GLOW_COLOR,
                            CHECK_GLOW_TRANSPARENT_COLOR}));
            glow.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        } finally {
            glow.dispose();
        }
    }

    private void updateCheckPulse() {
        if (isDisplayable() && boardController.getCheckedKingLocation() != null) {
            if (!checkPulseTimer.isRunning()) {
                checkPulseTimer.start();
            }
        } else {
            checkPulseTimer.stop();
            checkAlpha = MIN_CHECK_ALPHA;
            checkAlphaStep = CHECK_ALPHA_STEP;
        }
    }

    private void reportGameOver() {
        GameResult result = boardController.getResult();
        if (result != GameResult.IN_PROGRESS) {
            gameOverHandler.accept(result);
        }
    }

    private void pulseCheckGlow() {
        checkAlpha += checkAlphaStep;
        if (checkAlpha >= MAX_CHECK_ALPHA || checkAlpha <= MIN_CHECK_ALPHA) {
            checkAlpha = Math.max(MIN_CHECK_ALPHA, Math.min(MAX_CHECK_ALPHA, checkAlpha));
            checkAlphaStep = -checkAlphaStep;
        }
        repaint();
    }

    private void drawBoard(Graphics graphics) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Color squareColor = (row + column) % 2 == 0
                        ? LIGHT_SQUARE_COLOR
                        : DARK_SQUARE_COLOR;
                graphics.setColor(squareColor);
                graphics.fillRect(column * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    private void drawHillCrowns(Graphics graphics) {
        if (gameMode != GameMode.KING_OF_THE_HILL) {
            return;
        }
        Graphics2D crowns = (Graphics2D) graphics.create();
        try {
            crowns.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            crowns.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, CROWN_OPACITY));
            crowns.setColor(CROWN_COLOR);
            for (int row = CENTER_MIN; row <= CENTER_MAX; row++) {
                for (int column = CENTER_MIN; column <= CENTER_MAX; column++) {
                    int x = column * TILE_SIZE;
                    int y = row * TILE_SIZE;
                    crowns.translate(x, y);
                    crowns.fillPolygon(CROWN_X, CROWN_Y, CROWN_X.length);
                    crowns.translate(-x, -y);
                }
            }
        } finally {
            crowns.dispose();
        }
    }

    private void loadPieceImages() {
        loadPieceImage(PieceType.PAWN, PieceColor.WHITE, "images/white_pawn.png");
        loadPieceImage(PieceType.ROOK, PieceColor.WHITE, "images/white_rook.png");
        loadPieceImage(PieceType.KNIGHT, PieceColor.WHITE, "images/white_knight.png");
        loadPieceImage(PieceType.BISHOP, PieceColor.WHITE, "images/white_bishop.png");
        loadPieceImage(PieceType.QUEEN, PieceColor.WHITE, "images/white_queen.png");
        loadPieceImage(PieceType.KING, PieceColor.WHITE, "images/white_king.png");

        loadPieceImage(PieceType.PAWN, PieceColor.BLACK, "images/black_pawn.png");
        loadPieceImage(PieceType.ROOK, PieceColor.BLACK, "images/black_rook.png");
        loadPieceImage(PieceType.KNIGHT, PieceColor.BLACK, "images/black_knight.png");
        loadPieceImage(PieceType.BISHOP, PieceColor.BLACK, "images/black_bishop.png");
        loadPieceImage(PieceType.QUEEN, PieceColor.BLACK, "images/black_queen.png");
        loadPieceImage(PieceType.KING, PieceColor.BLACK, "images/black_king.png");
    }

    private void loadPieceImage(PieceType type, PieceColor color, String imagePath) {
        try (InputStream imageInputStream = getClass()
                .getClassLoader()
                .getResourceAsStream(imagePath)) {
            if (imageInputStream == null) {
                throw new IllegalStateException("Piece image not found: " + imagePath);
            }

            BufferedImage image = ImageIO.read(imageInputStream);
            if (image == null) {
                throw new IllegalStateException("Unable to read piece image: " + imagePath);
            }

            Map<PieceType, Image> pieceImages = color == PieceColor.WHITE
                    ? whitePieceImages
                    : blackPieceImages;
            pieceImages.put(type, image);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to load piece image: " + imagePath,
                    exception
            );
        }
    }

    private void drawPieces(Graphics graphics) {
        Piece[][] boardSnapshot = boardController.getBoardSnapshot();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = boardSnapshot[row][column];
                if (piece != null) {
                    Image pieceImage = piece.getColor() == PieceColor.WHITE
                            ? whitePieceImages.get(piece.getType())
                            : blackPieceImages.get(piece.getType());
                    graphics.drawImage(
                            pieceImage,
                            column * TILE_SIZE,
                            row * TILE_SIZE,
                            TILE_SIZE,
                            TILE_SIZE,
                            this
                    );
                }
            }
        }
    }

    private void drawSelectedSquare(Graphics graphics) {
        Location selectedSquare = boardController.getSelectedSquare();

        if (selectedSquare == null) {
            return;
        }

        graphics.setColor(SELECTED_SQUARE_COLOR);
        graphics.fillRect(
                selectedSquare.getColumn() * TILE_SIZE,
                selectedSquare.getRow() * TILE_SIZE,
                TILE_SIZE,
                TILE_SIZE
        );
    }

    private void drawMoveIndicators(Graphics graphics) {
        graphics.setColor(MOVE_INDICATOR_COLOR);

        for (Location highlightedSquare : boardController.getHighlightedSquares()) {
            int indicatorX = highlightedSquare.getColumn() * TILE_SIZE + MOVE_INDICATOR_OFFSET;
            int indicatorY = highlightedSquare.getRow() * TILE_SIZE + MOVE_INDICATOR_OFFSET;

            graphics.fillOval(
                    indicatorX,
                    indicatorY,
                    MOVE_INDICATOR_DIAMETER,
                    MOVE_INDICATOR_DIAMETER
            );
        }
    }

    private final class BoardMouseListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent event) {
            int clickedColumn = event.getX() / TILE_SIZE;
            int clickedRow = event.getY() / TILE_SIZE;

            if (clickedColumn < 0 || clickedColumn >= BOARD_SIZE
                    || clickedRow < 0 || clickedRow >= BOARD_SIZE) {
                return;
            }

            if (boardController.getResult() != GameResult.IN_PROGRESS) {
                return;
            }

            PieceColor turnBeforeClick = boardController.getCurrentTurn();
            boolean wasPromotionPending = boardController.isPromotionPending();
            boardController.handleSquareClick(new Location(clickedColumn, clickedRow));
            if (!wasPromotionPending && boardController.isPromotionPending()) {
                repaint();
                PieceType choice = promotionChooser.apply(turnBeforeClick);
                boardController.promotePawn(choice);
            }

            PieceColor turnAfterClick = boardController.getCurrentTurn();
            if (turnAfterClick != turnBeforeClick) {
                turnChangedHandler.run();
            }

            updateCheckPulse();
            repaint();
            reportGameOver();
        }
    }
}
