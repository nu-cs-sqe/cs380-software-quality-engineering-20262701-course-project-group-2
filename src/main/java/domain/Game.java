package domain;

import domain.piece.Bishop;
import domain.piece.Knight;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Queen;
import domain.piece.Rook;
import java.util.Set;

import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.PAWN;

public class Game {
    private static final int BOARD_SIZE = 8;

    private final Board board;
    private final GameHistory history;
    private final MoveGenerator moveGenerator;
    private final GameStatus gameStatus;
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
        gameStatus = new GameStatus(history, mode, moveGenerator);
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
        Piece destinationPiece = Board.pieceAt(snapshot, to);
        if (destinationPiece != null && destinationPiece.getType() == KING) {
            throw new IllegalArgumentException("Cannot capture a king");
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
        history.recordHalfMove(movingPiece, Board.pieceAt(snapshot, to) != null);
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
        Location corner = castleRookLocation(kingTo);
        board.movePiece(corner, moveGenerator.castleRookDestination(corner));
    }

    public Set<Location> getPlayableMoves(Set<Location> moves, Location from) {
        return moveGenerator.getPlayableMoves(board.getSnapshot(), moves, from);
    }

    public boolean isInCheck(PieceColor color) {
        return moveGenerator.isInCheck(board.getSnapshot(), color);
    }

    public boolean isCheckmate(PieceColor color) {
        return gameStatus.isCheckmate(board.getSnapshot(), color);
    }

    public boolean isStalemate(PieceColor color) {
        return gameStatus.isStalemate(board.getSnapshot(), color);
    }

    public boolean isDeadPosition() {
        return gameStatus.isDeadPosition(board.getSnapshot());
    }

    public boolean isCastleMove(Piece[][] snapshot, Location from, Location to) {
        return moveGenerator.isCastleMove(snapshot, from, to);
    }

    public Location castleRookLocation(Location kingDestination) {
        return moveGenerator.castleRookLocation(kingDestination);
    }

    public GameResult getResult() {
        if (hillWinner != GameResult.IN_PROGRESS) {
            return hillWinner;
        }
        return gameStatus.getResult(board.getSnapshot(), currentTurn);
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
