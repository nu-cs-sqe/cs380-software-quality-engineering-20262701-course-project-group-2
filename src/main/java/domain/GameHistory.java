package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;

public class GameHistory {
    private static final int WHITE_PAWN_START_ROW = 6;
    private static final int BLACK_PAWN_START_ROW = 1;
    private static final int WHITE_DOUBLE_ADVANCE = -2;
    private static final int BLACK_DOUBLE_ADVANCE = 2;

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
        return false;
    }

    public void disallowCastling(Piece piece, Location from, Location to) {
    }
}
