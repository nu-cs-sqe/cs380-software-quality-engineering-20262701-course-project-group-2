package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import java.util.ArrayList;
import java.util.List;

import static domain.piece.PieceType.KING;

final class GameHelpers {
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

    static List<Piece> findNonKingPieces(Piece[][] boardSnapshot) {
        List<Piece> nonKingPieces = new ArrayList<>();

        for (Piece[] row : boardSnapshot) {
            for (Piece piece : row) {
                if (piece != null && piece.getType() != KING) {
                    nonKingPieces.add(piece);
                }
            }
        }

        return nonKingPieces;
    }
}
