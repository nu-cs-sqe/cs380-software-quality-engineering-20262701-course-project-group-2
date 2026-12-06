package domain;

import domain.piece.PieceColor;
import domain.piece.PieceType;

public class GameHistory {
    private Location enPassantTarget;
    private PieceColor eligibleCapturer;

    public void recordMove(PieceType piece, PieceColor color, Location from, Location to) {
        enPassantTarget = null;
        eligibleCapturer = null;
        int startRow = color == PieceColor.WHITE ? 6 : 1;
        int advance = color == PieceColor.WHITE ? -2 : 2;
        if (piece == PieceType.PAWN && from.getRow() == startRow
                && from.getColumn() == to.getColumn()
                && to.getRow() - from.getRow() == advance) {
            enPassantTarget = new Location(from.getColumn(), (from.getRow() + to.getRow()) / 2);
            eligibleCapturer = color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
        }
    }

    public Location getEnPassantTarget(PieceColor capturingColor) {
        return capturingColor == eligibleCapturer ? enPassantTarget : null;
    }
}
