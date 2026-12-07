package domain;

import domain.piece.Bishop;
import domain.piece.Knight;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Queen;
import domain.piece.Rook;
import java.util.List;
import java.util.Set;

import static domain.piece.PieceType.BISHOP;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.KNIGHT;
import static domain.piece.PieceType.PAWN;

public class Game {
    private static final int BOARD_SIZE = 8;

    private final Board board;
    private final GameHistory history;
    private final MoveGenerator moveGenerator;
    private final GameMode mode;
    private PieceColor currentTurn;
    private boolean movePending;
    private GameResult hillWinner = GameResult.IN_PROGRESS;

    public Game() {
        this(new Board(), GameMode.CLASSIC);
    }

    public Game(Board board) {
        this(board, GameMode.CLASSIC);
    }

    public Game(GameMode mode) {
        this(new Board(), mode);
    }

    public Game(Board board, GameMode mode) {
        this(new InitialState(board), mode);
    }

    private Game(InitialState state, GameMode mode) {
        this.board = state.board;
        history = state.history;
        moveGenerator = new MoveGenerator(history);
        currentTurn = PieceColor.WHITE;
        this.mode = mode;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public GameMode getGameMode() {
        return mode;
    }

    public Piece[][] getBoardSnapshot() {
        return board.getSnapshot();
    }

    public boolean isPromotionRequired(Location location) {
        Piece piece = Board.pieceAt(board.getSnapshot(), location);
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
        PieceColor color = Board.pieceAt(board.getSnapshot(), location).getColor();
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
        Piece[][] snapshot = board.getSnapshot();
        Piece movingPiece = Board.pieceAt(snapshot, from);
        if (movingPiece == null) {
            throw new IllegalArgumentException("No piece at source square");
        }
        boolean enPassant = moveGenerator.isEnPassantMove(snapshot, from, to);
        boolean castle = moveGenerator.isCastleMove(snapshot, from, to);
        final boolean hillWin = isHillWinningMove(movingPiece, from, to);
        board.movePiece(from, to);
        if (enPassant) {
            board.removePiece(new Location(to.getColumn(), from.getRow()));
        }
        if (castle) {
            moveCastleRook(to);
        }
        history.recordMove(movingPiece, from, to);
        if (hillWin) {
            hillWinner = movingPiece.getColor() == PieceColor.WHITE
                    ? GameResult.WHITE_WINS_KING_OF_THE_HILL
                    : GameResult.BLACK_WINS_KING_OF_THE_HILL;
        }
        movePending = true;
    }

    private boolean isHillWinningMove(Piece piece, Location from, Location to) {
        return mode == GameMode.KING_OF_THE_HILL && piece.getType() == KING
                && piece.getColor() == currentTurn && GameHelpers.isCenterSquare(to)
                && getPlayableMoves(getLegalMoves(from), from).contains(to);
    }

    public void switchTurn() {
        currentTurn = currentTurn == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
        if (movePending) {
            history.recordPosition(positionKey());
            movePending = false;
        }
    }

    public Set<Location> getLegalMoves(Location from) {
        return moveGenerator.getLegalMovesWithSpecialMovesConsidered(board.getSnapshot(), from);
    }

    private void moveCastleRook(Location kingTo) {
        Location corner = moveGenerator.calculateCastleRookLocation(kingTo);
        board.movePiece(corner, moveGenerator.castleRookDestination(corner));
    }

    public Set<Location> getPlayableMoves(Set<Location> moves, Location from) {
        return moveGenerator.getPlayableMoves(board.getSnapshot(), moves, from);
    }

    public boolean isInCheck(PieceColor color) {
        return moveGenerator.isInCheck(board.getSnapshot(), color);
    }

    public boolean isCheckmate(PieceColor color) {
        return isInCheck(color) && !hasPlayableMove(color);
    }

    public boolean isStalemate(PieceColor color) {
        return !isInCheck(color) && !hasPlayableMove(color);
    }

    public boolean isDeadPosition() {
        Piece[][] snapshot = board.getSnapshot();
        List<Piece> nonKingPieces = GameHelpers.findNonKingPieces(snapshot);
        if (nonKingPieces.size() == 1) {
            PieceType type = nonKingPieces.get(0).getType();
            return type == KNIGHT || type == BISHOP;
        }
        return nonKingPieces.isEmpty() || GameHelpers.onlySameSquareColorBishops(snapshot);
    }

    private boolean hasPlayableMove(PieceColor color) {
        Piece[][] boardSnapshot = board.getSnapshot();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = boardSnapshot[row][column];

                if (piece == null || piece.getColor() != color) {
                    continue;
                }

                Location from = new Location(column, row);

                for (Location to : moveGenerator.getLegalMovesWithSpecialMovesConsidered(
                        boardSnapshot, from)) {
                    if (!moveGenerator.isInCheck(
                            moveGenerator.simulateMove(boardSnapshot, from, to), color)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean isCastleMove(Piece[][] snapshot, Location from, Location to) {
        return moveGenerator.isCastleMove(snapshot, from, to);
    }

    public Location calculateCastleRookLocation(Location kingDestination) {
        return moveGenerator.calculateCastleRookLocation(kingDestination);
    }

    public GameResult getResult() {
        if (hillWinner != GameResult.IN_PROGRESS) {
            return hillWinner;
        }
        if (isCheckmate(currentTurn)) {
            return currentTurn == PieceColor.WHITE
                    ? GameResult.BLACK_WINS
                    : GameResult.WHITE_WINS;
        }
        return checkDraw();
    }

    private GameResult checkDraw() {
        if (isStalemate(currentTurn)) {
            return GameResult.DRAW_STALEMATE;
        }
        if (history.isFivefoldRepetition()) {
            return GameResult.DRAW_FIVEFOLD_REPETITION;
        }
        if (mode == GameMode.CLASSIC && isDeadPosition()) {
            return GameResult.DRAW_DEAD_POSITION;
        }
        return GameResult.IN_PROGRESS;
    }

    private String positionKey() {
        Piece[][] snapshot = board.getSnapshot();
        StringBuilder position = new StringBuilder(
                GameHelpers.boardPositionKey(snapshot, currentTurn));
        position.append(history.getCastlingRightsKey()).append(':');
        Location target = history.getEnPassantTarget(currentTurn);
        if (target != null && moveGenerator.canCaptureEnPassant(snapshot, target, currentTurn)) {
            position.append(target.getColumn()).append(',').append(target.getRow());
        }
        return position.toString();
    }

    private static final class InitialState {
        private final Board board;
        private final GameHistory history;

        private InitialState(Board original) {
            board = new Board(original);
            history = new GameHistory();
            history.recordPosition(GameHelpers.boardPositionKey(board.getSnapshot(),
                    PieceColor.WHITE) + history.getCastlingRightsKey() + ':');
        }
    }
}
