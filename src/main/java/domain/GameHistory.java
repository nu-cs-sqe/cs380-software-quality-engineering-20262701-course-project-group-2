package domain;

import domain.piece.PieceColor;
import domain.piece.PieceType;

public class GameHistory {
    private Location enPassantTarget;
    private PieceColor eligibleCapturer;

    public void recordMove(PieceType piece, PieceColor color, Location from, Location to) {
        if (piece == PieceType.PAWN && color == PieceColor.WHITE
                && from.getRow() - to.getRow() == 2) {
            enPassantTarget = new Location(from.getColumn(), from.getRow() - 1);
            eligibleCapturer = PieceColor.BLACK;
        }
    }

    public Location getEnPassantTarget(PieceColor capturingColor) {
        return capturingColor == eligibleCapturer ? enPassantTarget : null;
    }
}
