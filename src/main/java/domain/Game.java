package domain;

import domain.piece.Bishop;
import domain.piece.Knight;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Queen;
import domain.piece.Rook;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.PAWN;

public class Game {
    private static final int BOARD_SIZE = 8;

    private final Board board;
    private PieceColor currentTurn;

    public Game() {
        this(new Board());
    }

    public Game(Board board) {
        this.board = new Board(board);
        currentTurn = PieceColor.WHITE;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public Piece[][] getBoardSnapshot() {
        return board.getSnapshot();
    }

    public boolean isPromotionRequired(Location location) {
        Piece piece = pieceAt(board.getSnapshot(), location);
        if (piece == null || piece.getType() != PAWN) {
            return false;
        }
        int promotionRow = piece.getColor() == PieceColor.WHITE ? 0 : BOARD_SIZE - 1;
        return location.getRow() == promotionRow;
    }

    public void promotePawn(Location location, PieceType promotionType) {
        if (!isPromotionRequired(location)) {
            throw new IllegalStateException("No pawn eligible for promotion at this location");
        }
        PieceColor color = pieceAt(board.getSnapshot(), location).getColor();
        Piece replacement;
        switch (promotionType) {
            case ROOK:
                replacement = new Rook(color);
                break;
            case BISHOP:
                replacement = new Bishop(color);
                break;
            case KNIGHT:
                replacement = new Knight(color);
                break;
            case QUEEN:
                replacement = new Queen(color);
                break;
            default:
                throw new IllegalArgumentException("Invalid promotion piece: " + promotionType);
        }
        board.replacePiece(location, replacement);
    }

    public void movePiece(Location from, Location to) {
        board.movePiece(from, to);
    }

    public void switchTurn() {
        currentTurn = currentTurn == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }

    public Set<Location> getLegalMoves(Location from) {
        return getLegalMoves(board.getSnapshot(), from);
    }

    private static Set<Location> getLegalMoves(Piece[][] boardSnapshot, Location from) {
        Piece currentPiece = pieceAt(boardSnapshot, from);
        Set<Location> legalMoves = new HashSet<>();

        for (Location candidate : currentPiece.getValidMoves(from)) {
            boolean pathAvailable = isPathAvailableForPiece(
                    boardSnapshot, currentPiece, from, candidate);
            if (!isBlockedByFriendly(boardSnapshot, currentPiece, candidate) && pathAvailable) {
                legalMoves.add(candidate);
            }
        }

        if (currentPiece.getType() == PAWN) {
            legalMoves.addAll(getPawnCaptures(boardSnapshot, currentPiece, from));
        }

        return Collections.unmodifiableSet(legalMoves);
    }

    public Set<Location> getPlayableMoves(Set<Location> moves, Location from) {
        Piece[][] boardSnapshot = board.getSnapshot();
        Piece piece = pieceAt(boardSnapshot, from);
        Set<Location> playableMoves = new HashSet<>();

        for (Location candidate : moves) {
            if (!isInCheck(afterMove(boardSnapshot, from, candidate), piece.getColor())) {
                playableMoves.add(candidate);
            }
        }

        return Collections.unmodifiableSet(playableMoves);
    }

    public boolean isInCheck(PieceColor color) {
        return isInCheck(board.getSnapshot(), color);
    }

    private static boolean isInCheck(Piece[][] boardSnapshot, PieceColor color) {
        Location king = findKing(boardSnapshot, color);

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = boardSnapshot[row][column];

                if (piece == null || piece.getColor() == color) {
                    continue;
                }

                if (getLegalMoves(boardSnapshot, new Location(column, row)).contains(king)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isCheckmate(PieceColor color) {
        if (!isInCheck(color)) {
            return false;
        }

        Piece[][] boardSnapshot = board.getSnapshot();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = boardSnapshot[row][column];

                if (piece == null || piece.getColor() != color) {
                    continue;
                }

                Location from = new Location(column, row);

                for (Location to : getLegalMoves(boardSnapshot, from)) {
                    if (!isInCheck(afterMove(boardSnapshot, from, to), color)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public GameResult getResult() {
        if (isCheckmate(currentTurn)) {
            return currentTurn == PieceColor.WHITE
                    ? GameResult.BLACK_WINS
                    : GameResult.WHITE_WINS;
        }
        return GameResult.IN_PROGRESS;
    }

    private static Piece[][] afterMove(Piece[][] boardSnapshot, Location from, Location to) {
        Piece[][] movedBoard = new Piece[BOARD_SIZE][];

        for (int row = 0; row < BOARD_SIZE; row++) {
            movedBoard[row] = boardSnapshot[row].clone();
        }

        movedBoard[to.getRow()][to.getColumn()] = movedBoard[from.getRow()][from.getColumn()];
        movedBoard[from.getRow()][from.getColumn()] = null;

        return movedBoard;
    }

    private static Location findKing(Piece[][] boardState, PieceColor color) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = boardState[row][column];

                if (piece != null && piece.getType() == KING && piece.getColor() == color) {
                    return new Location(column, row);
                }
            }
        }

        throw new IllegalStateException("No king of " + color + " on the board");
    }

    private static Piece pieceAt(Piece[][] boardState, Location location) {
        return boardState[location.getRow()][location.getColumn()];
    }

    private static boolean isPathAvailableForPiece(
            Piece[][] boardState, Piece piece, Location from, Location destination) {
        switch (piece.getType()) {
            case KNIGHT:
                return true;
            case PAWN:
                return isPathClear(boardState, from, destination)
                        && pieceAt(boardState, destination) == null;
            default:
                return isPathClear(boardState, from, destination);
        }
    }

    private static boolean isBlockedByFriendly(
            Piece[][] boardState, Piece piece, Location destination) {
        Piece destinationPiece = pieceAt(boardState, destination);
        return destinationPiece != null && destinationPiece.getColor() == piece.getColor();
    }

    private static boolean isPathClear(Piece[][] boardState, Location from, Location to) {
        int columnStep = Integer.signum(to.getColumn() - from.getColumn());
        int rowStep = Integer.signum(to.getRow() - from.getRow());

        int column = from.getColumn() + columnStep;
        int row = from.getRow() + rowStep;

        while (column != to.getColumn() || row != to.getRow()) {
            if (pieceAt(boardState, new Location(column, row)) != null) {
                return false;
            }
            column += columnStep;
            row += rowStep;
        }

        return true;
    }

    private static Set<Location> getPawnCaptures(Piece[][] boardState, Piece pawn, Location from) {
        int direction = pawn.getColor() == PieceColor.WHITE ? -1 : 1;
        int row = from.getRow() + direction;
        Set<Location> captureSet = new HashSet<>();

        for (int columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
            int column = from.getColumn() + columnOffset;

            if (column < 0 || column >= BOARD_SIZE || row < 0 || row >= BOARD_SIZE) {
                continue;
            }

            Location destination = new Location(column, row);

            Piece destinationPiece = pieceAt(boardState, destination);

            if (destinationPiece != null && destinationPiece.getColor() != pawn.getColor()) {
                captureSet.add(destination);
            }
        }

        return captureSet;
    }
}
