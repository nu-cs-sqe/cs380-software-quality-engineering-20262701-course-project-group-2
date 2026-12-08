package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GameHistory {
    private static final int WHITE_PAWN_START_ROW = 6;
    private static final int BLACK_PAWN_START_ROW = 1;
    private static final int WHITE_DOUBLE_ADVANCE = -2;
    private static final int BLACK_DOUBLE_ADVANCE = 2;
    private static final int FIVEFOLD_THRESHOLD = 5;
    private static final int LAST_BOARD_INDEX = 7;
    private static final int SEVENTY_FIVE_MOVE_LIMIT = 150;

    private final Set<Location> rookLocationsWhereCastlingAllowed = new HashSet<>(Set.of(
            new Location(0, 0), new Location(LAST_BOARD_INDEX, 0),
            new Location(0, LAST_BOARD_INDEX),
            new Location(LAST_BOARD_INDEX, LAST_BOARD_INDEX)));
    private Location enPassantTarget;
    private PieceColor eligibleCapturer;
    private final Map<String, Integer> positionCounts = new HashMap<>();
    private String currentPosition;
    private int quietHalfMoveCount;

    public void recordMove(Piece piece, Location from, Location to) {
        disallowCastling(piece, from, to);
        PieceColor color = piece.getColor();
        enPassantTarget = null;
        eligibleCapturer = null;
        int startRow = color == PieceColor.WHITE
                ? WHITE_PAWN_START_ROW : BLACK_PAWN_START_ROW;
        int advance = color == PieceColor.WHITE
                ? WHITE_DOUBLE_ADVANCE : BLACK_DOUBLE_ADVANCE;
        if (piece.getType() == PieceType.PAWN && from.getRow() == startRow
                && from.getColumn() == to.getColumn()
                && to.getRow() - from.getRow() == advance) {
            enPassantTarget = new Location(from.getColumn(), (from.getRow() + to.getRow()) / 2);
            eligibleCapturer = color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
        }
    }

    public Location getEnPassantTarget(PieceColor capturingColor) {
        return capturingColor == eligibleCapturer ? enPassantTarget : null;
    }

    public boolean canCastle(Location rookLocation) {
        return rookLocationsWhereCastlingAllowed.contains(rookLocation);
    }

    public String getCastlingRightsKey() {
        StringBuilder rights = new StringBuilder();
        if (canCastle(new Location(LAST_BOARD_INDEX, LAST_BOARD_INDEX))) {
            rights.append('K');
        }
        if (canCastle(new Location(0, LAST_BOARD_INDEX))) {
            rights.append('Q');
        }
        if (canCastle(new Location(LAST_BOARD_INDEX, 0))) {
            rights.append('k');
        }
        if (canCastle(new Location(0, 0))) {
            rights.append('q');
        }
        return rights.length() == 0 ? "-" : rights.toString();
    }

    public void disallowCastling(Piece piece, Location from, Location to) {
        if (piece.getType() == PieceType.KING) {
            rookLocationsWhereCastlingAllowed.removeIf(rook -> rook.getRow() == from.getRow());
        }
        if (piece.getType() == PieceType.ROOK) {
            rookLocationsWhereCastlingAllowed.remove(from);
        }
        rookLocationsWhereCastlingAllowed.remove(to);
    }

    public void recordPosition(String positionKey) {
        currentPosition = positionKey;
        positionCounts.merge(positionKey, 1, Integer::sum);
    }

    public int getCurrentPositionCount() {
        return positionCounts.getOrDefault(currentPosition, 0);
    }

    public boolean isFivefoldRepetition() {
        return getCurrentPositionCount() >= FIVEFOLD_THRESHOLD;
    }

    public void recordHalfMove(Piece piece, boolean capture) {
        boolean resetsCount = piece.getType() == PieceType.PAWN || capture;
        quietHalfMoveCount = resetsCount ? 0 : quietHalfMoveCount + 1;
    }

    public boolean isSeventyFiveMoveDraw() {
        return quietHalfMoveCount >= SEVENTY_FIVE_MOVE_LIMIT;
    }
}
