package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.PAWN;
import static domain.piece.PieceType.ROOK;

final class MoveGenerator {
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

    private final GameHistory history;

    MoveGenerator(GameHistory history) {
        this.history = history;
    }

    Set<Location> getLegalMovesWithSpecialMovesConsidered(Piece[][] snapshot, Location from) {
        Set<Location> moves = legalMoves(snapshot, from);
        Piece piece = Board.pieceAt(snapshot, from);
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

    Set<Location> getPlayableMoves(Piece[][] snapshot, Set<Location> moves, Location from) {
        Piece piece = Board.pieceAt(snapshot, from);
        Set<Location> playableMoves = new HashSet<>();

        for (Location candidate : moves) {
            if (!isInCheck(simulateMove(snapshot, from, candidate), piece.getColor())) {
                playableMoves.add(candidate);
            }
        }

        return Collections.unmodifiableSet(playableMoves);
    }

    boolean isInCheck(Piece[][] snapshot, PieceColor color) {
        Location king = Board.findKing(snapshot, color);

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = snapshot[row][column];

                if (piece == null || piece.getColor() == color) {
                    continue;
                }

                if (legalMoves(snapshot, new Location(column, row)).contains(king)) {
                    return true;
                }
            }
        }

        return false;
    }

    boolean isCastleMove(Piece[][] snapshot, Location from, Location to) {
        Piece king = Board.pieceAt(snapshot, from);
        PieceColor color = king.getColor();
        int homeRow = color == PieceColor.WHITE ? WHITE_HOME_ROW : BLACK_HOME_ROW;
        if (!isCastleDestination(to, homeRow)) {
            return false;
        }
        Location corner = calculateCastleRookLocation(to);
        Piece rook = Board.pieceAt(snapshot, corner);
        return king.getType() == KING
                && from.getColumn() == KING_HOME_COLUMN && from.getRow() == homeRow
                && history.canCastle(corner)
                && isRookOfColor(rook, color)
                && Board.isPathClear(snapshot, from, corner)
                && isSafeCastlePath(snapshot, from, to, corner);
    }

    Location calculateCastleRookLocation(Location kingDestination) {
        if (kingDestination.getColumn() == KING_SIDE_CASTLE_COLUMN) {
            return new Location(KING_SIDE_ROOK_COLUMN, kingDestination.getRow());
        }
        if (kingDestination.getColumn() == QUEEN_SIDE_CASTLE_COLUMN) {
            return new Location(QUEEN_SIDE_ROOK_COLUMN, kingDestination.getRow());
        }
        return null;
    }

    Location castleRookDestination(Location corner) {
        return new Location(KING_HOME_COLUMN + side(corner), corner.getRow());
    }

    boolean isEnPassantMove(Piece[][] snapshot, Location from, Location to) {
        Piece moving = Board.pieceAt(snapshot, from);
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

    boolean canCaptureEnPassant(Piece[][] snapshot, Location target, PieceColor turn) {
        int row = turn == PieceColor.WHITE ? WHITE_EN_PASSANT_ROW : BLACK_EN_PASSANT_ROW;
        for (int offset = -1; offset <= 1; offset += 2) {
            int column = target.getColumn() + offset;
            if (column < 0 || column >= BOARD_SIZE) {
                continue;
            }
            Location from = new Location(column, row);
            Piece pawn = Board.pieceAt(snapshot, from);
            if (pawn != null && pawn.getType() == PAWN && pawn.getColor() == turn
                    && isEnPassantMove(snapshot, from, target)
                    && !isInCheck(simulateMove(snapshot, from, target), turn)) {
                return true;
            }
        }
        return false;
    }

    Piece[][] simulateMove(Piece[][] snapshot, Location from, Location to) {
        Piece[][] moved = Board.afterMove(snapshot, from, to);
        if (isEnPassantMove(snapshot, from, to)) {
            moved[from.getRow()][to.getColumn()] = null;
        }
        return moved;
    }

    private static Set<Location> legalMoves(Piece[][] snapshot, Location from) {
        Piece currentPiece = Board.pieceAt(snapshot, from);
        Set<Location> legalMoves = new HashSet<>();

        for (Location candidate : currentPiece.getValidMoves(from)) {
            boolean pathAvailable = isPathAvailableForPiece(
                    snapshot, currentPiece, from, candidate);
            if (!Board.isBlockedByFriendly(snapshot, currentPiece, candidate)
                    && pathAvailable) {
                legalMoves.add(candidate);
            }
        }

        if (currentPiece.getType() == PAWN) {
            legalMoves.addAll(getPawnCaptures(snapshot, currentPiece, from));
        }

        return Collections.unmodifiableSet(legalMoves);
    }

    private static Set<Location> getPawnCaptures(Piece[][] snapshot, Piece pawn, Location from) {
        int direction = pawn.getColor() == PieceColor.WHITE ? -1 : 1;
        int row = from.getRow() + direction;
        Set<Location> captureSet = new HashSet<>();

        for (int columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
            int column = from.getColumn() + columnOffset;

            if (column < 0 || column >= snapshot.length
                    || row < 0 || row >= snapshot.length) {
                continue;
            }

            Location destination = new Location(column, row);
            Piece destinationPiece = Board.pieceAt(snapshot, destination);

            if (destinationPiece != null && destinationPiece.getColor() != pawn.getColor()) {
                captureSet.add(destination);
            }
        }

        return captureSet;
    }

    private static boolean isCastleCandidate(Piece[][] snapshot, Location from) {
        Piece piece = Board.pieceAt(snapshot, from);
        return piece.getType() == KING
                && from.getColumn() == KING_HOME_COLUMN
                && (from.getRow() == WHITE_HOME_ROW || from.getRow() == BLACK_HOME_ROW);
    }

    private static boolean isValidEnPassantTarget(Piece[][] snapshot, Location from,
                                                  Location to, Location target) {
        PieceColor color = Board.pieceAt(snapshot, from).getColor();
        int startRow = color == PieceColor.WHITE ? WHITE_EN_PASSANT_ROW : BLACK_EN_PASSANT_ROW;
        int direction = color == PieceColor.WHITE ? -1 : 1;
        return target != null && target.equals(to) && from.getRow() == startRow
                && to.getRow() == from.getRow() + direction
                && Math.abs(to.getColumn() - from.getColumn()) == 1
                && Board.pieceAt(snapshot, to) == null;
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
        PieceColor color = Board.pieceAt(snapshot, from).getColor();
        Location transit = new Location(KING_HOME_COLUMN + side(corner), to.getRow());
        return !isInCheck(snapshot, color)
                && !isInCheck(simulateMove(snapshot, from, to), color)
                && !isInCheck(simulateMove(snapshot, from, transit), color);
    }

    private static boolean isPathAvailableForPiece(
            Piece[][] boardState, Piece piece, Location from, Location destination) {
        switch (piece.getType()) {
            case KNIGHT:
                return true;
            case PAWN:
                return Board.isPathClear(boardState, from, destination)
                        && Board.pieceAt(boardState, destination) == null;
            default:
                return Board.isPathClear(boardState, from, destination);
        }
    }

    private static int side(Location corner) {
        return Integer.signum(corner.getColumn() - KING_HOME_COLUMN);
    }
}
