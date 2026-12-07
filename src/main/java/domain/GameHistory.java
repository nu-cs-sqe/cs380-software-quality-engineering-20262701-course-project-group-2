package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.HashSet;
import java.util.Set;

public class GameHistory {
    private static final int WHITE_PAWN_START_ROW = 6;
    private static final int BLACK_PAWN_START_ROW = 1;
    private static final int WHITE_DOUBLE_ADVANCE = -2;
    private static final int BLACK_DOUBLE_ADVANCE = 2;
    private static final int WHITE_HOME_ROW = 7;
    private static final int BLACK_HOME_ROW = 0;

    private final Set<Location> rookLocationsWhereCastlingAllowed = new HashSet<>(Set.of(
            new Location(0, 0), new Location(7, 0), new Location(0, 7), new Location(7, 7)));
    private Location enPassantTarget;
    private PieceColor eligibleCapturer;

    public void recordMove(Piece piece, Location from, Location to) {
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

    public void disallowCastling(Piece piece, Location from, Location to) {
        if (piece.getType() == PieceType.KING) {
            int homeRow = piece.getColor() == PieceColor.WHITE ? WHITE_HOME_ROW : BLACK_HOME_ROW;
            rookLocationsWhereCastlingAllowed.removeIf(rook -> rook.getRow() == from.getRow()
                    || rook.getRow() == homeRow);
        }
        if (piece.getType() == PieceType.ROOK) {
            rookLocationsWhereCastlingAllowed.remove(from);
        }
        rookLocationsWhereCastlingAllowed.remove(to);
    }
}
