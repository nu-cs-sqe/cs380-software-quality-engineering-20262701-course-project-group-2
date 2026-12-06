package domain;

import domain.piece.PieceColor;
import domain.piece.PieceType;

public class GameHistory {
    private Location enPassantTarget;
    private PieceColor eligibleCapturer;

    public void recordMove(PieceType piece, PieceColor color, Location from, Location to) {
        enPassantTarget = null;
        eligibleCapturer = null;
        if (piece == PieceType.PAWN && Math.abs(from.getRow() - to.getRow()) == 2) {
            enPassantTarget = new Location(from.getColumn(), (from.getRow() + to.getRow()) / 2);
            eligibleCapturer = color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
        }
    }

    public Location getEnPassantTarget(PieceColor capturingColor) {
        return capturingColor == eligibleCapturer ? enPassantTarget : null;
    }
}
