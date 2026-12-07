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
import java.util.List;
import java.util.Set;

import static domain.piece.PieceType.BISHOP;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.KNIGHT;
import static domain.piece.PieceType.PAWN;
import static domain.piece.PieceType.ROOK;

public class Game {
    private static final int BOARD_SIZE = 8;
    private static final int WHITE_EN_PASSANT_ROW = 3;
    private static final int BLACK_EN_PASSANT_ROW = 4;
    private static final int KING_HOME_COLUMN = 4;
    private static final int KING_SIDE_CASTLE_COLUMN = 6;
    private static final int QUEEN_SIDE_CASTLE_COLUMN = 2;
    private static final int WHITE_HOME_ROW = 7;
    private static final int BLACK_HOME_ROW = 0;
    private static final int KING_SIDE_ROOK_COLUMN = 7;
    private static final int QUEEN_SIDE_ROOK_COLUMN = 0;

    private final Board board;
    private final GameHistory history;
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
        Piece[][] snapshot = board.getSnapshot();
        Piece movingPiece = pieceAt(snapshot, from);
        if (movingPiece == null) {
            throw new IllegalArgumentException("No piece at source square");
        }
        boolean enPassant = isEnPassantMove(snapshot, from, to);
        boolean castle = isCastleMove(snapshot, from, to);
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
        return getLegalMovesWithEnPassant(board.getSnapshot(), from);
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
            legalMoves.addAll(GameHelpers.getPawnCaptures(boardSnapshot, currentPiece, from));
        }

        return Collections.unmodifiableSet(legalMoves);
    }

    private void moveCastleRook(Location kingTo) {
        Location corner = calculateCastleRookLocation(kingTo);
        board.movePiece(corner, new Location(KING_HOME_COLUMN + side(corner), kingTo.getRow()));
    }

    private static boolean isCastleCandidate(Piece[][] snapshot, Location from) {
        Piece piece = pieceAt(snapshot, from);
        return piece.getType() == KING
                && from.getColumn() == KING_HOME_COLUMN
                && (from.getRow() == WHITE_HOME_ROW || from.getRow() == BLACK_HOME_ROW);
    }

    private Set<Location> getLegalMovesWithEnPassant(Piece[][] snapshot, Location from) {
        Set<Location> moves = getLegalMoves(snapshot, from);
        Piece piece = pieceAt(snapshot, from);
        if (isCastleCandidate(snapshot, from)) {
            Set<Location> withCastle = new HashSet<>(moves);
            for (int column : new int[] {KING_SIDE_CASTLE_COLUMN, QUEEN_SIDE_CASTLE_COLUMN}) {
                Location destination = new Location(column, from.getRow());
                if (isCastleMove(snapshot, from, destination)) {
                    withCastle.add(destination);
                }
            }
            moves = withCastle;
        }
        if (piece.getType() == PAWN) {
            Location target = history.getEnPassantTarget(piece.getColor());
            if (target != null && isEnPassantMove(snapshot, from, target)) {
                Set<Location> withEnPassant = new HashSet<>(moves);
                withEnPassant.add(target);
                return Collections.unmodifiableSet(withEnPassant);
            }
        }
        return moves;
    }

    private boolean isEnPassantMove(Piece[][] snapshot, Location from, Location to) {
        Piece moving = pieceAt(snapshot, from);
        if (moving.getType() != PAWN) {
            return false;
        }
        PieceColor color = moving.getColor();
        Location target = history.getEnPassantTarget(color);
        if (!isValidEnPassantTarget(snapshot, from, to, target)) {
            return false;
        }
        Piece captured = snapshot[from.getRow()][to.getColumn()];
        return captured != null && captured.getType() == PAWN
                && captured.getColor() != color;
    }

    private static boolean isValidEnPassantTarget(Piece[][] snapshot, Location from,
                                                  Location to, Location target) {
        PieceColor color = pieceAt(snapshot, from).getColor();
        int startRow = color == PieceColor.WHITE ? WHITE_EN_PASSANT_ROW : BLACK_EN_PASSANT_ROW;
        int direction = color == PieceColor.WHITE ? -1 : 1;
        return target != null && target.equals(to) && from.getRow() == startRow
                && to.getRow() == from.getRow() + direction
                && Math.abs(to.getColumn() - from.getColumn()) == 1
                && pieceAt(snapshot, to) == null;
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

                for (Location to : getLegalMovesWithEnPassant(boardSnapshot, from)) {
                    if (!isInCheck(afterMove(boardSnapshot, from, to), color)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean isCastleMove(Piece[][] snapshot, Location from, Location to) {
        Piece king = pieceAt(snapshot, from);
        PieceColor color = king.getColor();
        int homeRow = color == PieceColor.WHITE ? WHITE_HOME_ROW : BLACK_HOME_ROW;
        if (!isCastleDestination(to, homeRow)) {
            return false;
        }
        Location corner = calculateCastleRookLocation(to);
        Piece rook = pieceAt(snapshot, corner);
        return king.getType() == KING
                && from.getColumn() == KING_HOME_COLUMN && from.getRow() == homeRow
                && history.canCastle(corner)
                && isRookOfColor(rook, color)
                && isPathClear(snapshot, from, corner)
                && isSafeCastlePath(snapshot, from, to, corner);
    }

    private static boolean isCastleDestination(Location destination, int homeRow) {
        return destination.getRow() == homeRow
                && (destination.getColumn() == KING_SIDE_CASTLE_COLUMN
                        || destination.getColumn() == QUEEN_SIDE_CASTLE_COLUMN);
    }

    private static boolean isRookOfColor(Piece rook, PieceColor color) {
        return rook != null && rook.getType() == ROOK && rook.getColor() == color;
    }

    private boolean isSafeCastlePath(
            Piece[][] snapshot, Location from, Location to, Location corner) {
        PieceColor color = pieceAt(snapshot, from).getColor();
        Location transit = new Location(KING_HOME_COLUMN + side(corner), to.getRow());
        return !isInCheck(snapshot, color)
                && !isInCheck(afterMove(snapshot, from, to), color)
                && !isInCheck(afterMove(snapshot, from, transit), color);
    }

    public Location calculateCastleRookLocation(Location kingDestination) {
        if (kingDestination.getColumn() == KING_SIDE_CASTLE_COLUMN) {
            return new Location(KING_SIDE_ROOK_COLUMN, kingDestination.getRow());
        }
        if (kingDestination.getColumn() == QUEEN_SIDE_CASTLE_COLUMN) {
            return new Location(QUEEN_SIDE_ROOK_COLUMN, kingDestination.getRow());
        }
        return null;
    }

    private static int side(Location corner) {
        return Integer.signum(corner.getColumn() - KING_HOME_COLUMN);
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
        if (target != null && canCaptureEnPassant(snapshot, target)) {
            position.append(target.getColumn()).append(',').append(target.getRow());
        }
        return position.toString();
    }

    private boolean canCaptureEnPassant(Piece[][] snapshot, Location target) {
        int row = currentTurn == PieceColor.WHITE ? WHITE_EN_PASSANT_ROW : BLACK_EN_PASSANT_ROW;
        for (int offset = -1; offset <= 1; offset += 2) {
            int column = target.getColumn() + offset;
            if (column < 0 || column >= BOARD_SIZE) {
                continue;
            }
            Location from = new Location(column, row);
            Piece pawn = pieceAt(snapshot, from);
            if (pawn != null && pawn.getType() == PAWN && pawn.getColor() == currentTurn
                    && isEnPassantMove(snapshot, from, target)
                    && !isInCheck(afterMove(snapshot, from, target), currentTurn)) {
                return true;
            }
        }
        return false;
    }

    private Piece[][] afterMove(Piece[][] boardSnapshot, Location from, Location to) {
        Piece[][] movedBoard = new Piece[BOARD_SIZE][];

        for (int row = 0; row < BOARD_SIZE; row++) {
            movedBoard[row] = boardSnapshot[row].clone();
        }

        movedBoard[to.getRow()][to.getColumn()] = movedBoard[from.getRow()][from.getColumn()];
        movedBoard[from.getRow()][from.getColumn()] = null;
        if (isEnPassantMove(boardSnapshot, from, to)) {
            movedBoard[from.getRow()][to.getColumn()] = null;
        }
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
