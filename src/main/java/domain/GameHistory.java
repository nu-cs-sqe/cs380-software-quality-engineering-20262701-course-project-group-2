package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.HashMap;
import java.util.Map;

public class GameHistory {
    private static final int WHITE_PAWN_START_ROW = 6;
    private static final int BLACK_PAWN_START_ROW = 1;
    private static final int WHITE_DOUBLE_ADVANCE = -2;
    private static final int BLACK_DOUBLE_ADVANCE = 2;
    private static final int FIVEFOLD_THRESHOLD = 5;

    private Location enPassantTarget;
    private PieceColor eligibleCapturer;
    private final Map<String, Integer> positionCounts = new HashMap<>();
    private String currentPosition;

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
}
