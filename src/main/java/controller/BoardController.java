package controller;

import domain.Game;
import domain.GameMode;
import domain.GameResult;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.Set;

public class BoardController {
    private static final int BOARD_SIZE = 8;

    private final Game game;
    private Location selectedSquare;
    private Location pendingPromotionSquare;
    private Set<Location> highlightedSquares = Set.of();

    public BoardController(Game game) {
        this.game = game;
    }

    public Piece[][] getBoardSnapshot() {
        return game.getBoardSnapshot();
    }

    public PieceColor getCurrentTurn() {
        return game.getCurrentTurn();
    }

    public GameMode getGameMode() {
        return game.getGameMode();
    }

    public GameResult getResult() {
        return game.getResult();
    }

    public Location getCheckedKingLocation() {
        PieceColor color = game.getCurrentTurn();
        if (!game.isInCheck(color)) {
            return null;
        }
        Piece[][] snapshot = game.getBoardSnapshot();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = snapshot[row][column];
                if (piece != null && piece.getType() == PieceType.KING
                        && piece.getColor() == color) {
                    return new Location(column, row);
                }
            }
        }
        throw new IllegalStateException("Checked king not found");
    }

    public Location getSelectedSquare() {
        return selectedSquare;
    }

    public Set<Location> getHighlightedSquares() {
        return highlightedSquares;
    }

    public boolean isPromotionPending() {
        return pendingPromotionSquare != null;
    }

    public void handleSquareClick(Location location) {
        if (isPromotionPending() || !isInsideBoard(location)
                || game.getResult() != GameResult.IN_PROGRESS) {
            return;
        }
        if (highlightedSquares.contains(location)) {
            moveSelectedPieceTo(location);
        } else if (isOwnPiece(location) && !location.equals(selectedSquare)) {
            select(location);
        } else {
            deselect();
        }
    }

    public void promotePawn(PieceType promotionType) {
        if (!isPromotionPending()) {
            throw new IllegalStateException("No pawn is pending promotion");
        }
        game.promotePawn(pendingPromotionSquare, promotionType);
        pendingPromotionSquare = null;
        game.switchTurn();
    }

    private boolean isInsideBoard(Location location) {
        int column = location.getColumn();
        int row = location.getRow();
        return column >= 0 && column < BOARD_SIZE && row >= 0 && row < BOARD_SIZE;
    }

    private void moveSelectedPieceTo(Location destination) {
        game.movePiece(selectedSquare, destination);
        if (game.isPromotionRequired(destination)) {
            pendingPromotionSquare = destination;
        } else {
            game.switchTurn();
        }
        deselect();
    }

    private boolean isOwnPiece(Location location) {
        Piece piece = game.getBoardSnapshot()[location.getRow()][location.getColumn()];
        return piece != null && piece.getColor() == game.getCurrentTurn();
    }

    private void select(Location location) {
        selectedSquare = location;
        highlightedSquares = Set.copyOf(
                game.getPlayableMoves(game.getLegalMoves(location), location)
        );
    }

    private void deselect() {
        selectedSquare = null;
        highlightedSquares = Set.of();
    }
}
