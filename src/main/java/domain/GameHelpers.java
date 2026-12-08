package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;

final class GameHelpers {
    private static final int BOARD_SIZE = 8;

    private GameHelpers() {
    }

    static String boardPositionKey(Piece[][] snapshot, PieceColor turn) {
        StringBuilder position = new StringBuilder();
        for (Piece[] row : snapshot) {
            for (Piece piece : row) {
                if (piece == null) {
                    position.append("-;");
                } else {
                    position.append(piece.getColor()).append('_')
                            .append(piece.getType()).append(';');
                }
            }
        }
        return position.append(turn).append(':').toString();
    }

    static boolean isCenterSquare(Location square) {
        int centerMin = BOARD_SIZE / 2 - 1;
        int centerMax = BOARD_SIZE / 2;
        return square.getColumn() >= centerMin && square.getColumn() <= centerMax
                && square.getRow() >= centerMin && square.getRow() <= centerMax;
    }
}
