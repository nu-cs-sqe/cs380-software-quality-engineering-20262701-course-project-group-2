package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static domain.piece.PieceType.BISHOP;
import static domain.piece.PieceType.KING;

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

    static boolean onlySameSquareColorBishops(Piece[][] snapshot) {
        int bishopSquareColor = -1;
        for (int row = 0; row < snapshot.length; row++) {
            for (int column = 0; column < snapshot[row].length; column++) {
                Piece piece = snapshot[row][column];
                if (piece == null || piece.getType() == KING) {
                    continue;
                }
                if (piece.getType() != BISHOP) {
                    return false;
                }
                int squareColor = (row + column) % 2;
                if (bishopSquareColor >= 0 && bishopSquareColor != squareColor) {
                    return false;
                }
                bishopSquareColor = squareColor;
            }
        }
        return bishopSquareColor >= 0;
    }

    static Set<Location> getPawnCaptures(Piece[][] boardState, Piece pawn, Location from) {
        int direction = pawn.getColor() == PieceColor.WHITE ? -1 : 1;
        int row = from.getRow() + direction;
        Set<Location> captureSet = new HashSet<>();

        for (int columnOffset = -1; columnOffset <= 1; columnOffset += 2) {
            int column = from.getColumn() + columnOffset;

            if (column < 0 || column >= boardState.length
                    || row < 0 || row >= boardState.length) {
                continue;
            }

            Location destination = new Location(column, row);

            Piece destinationPiece = boardState[destination.getRow()][destination.getColumn()];

            if (destinationPiece != null && destinationPiece.getColor() != pawn.getColor()) {
                captureSet.add(destination);
            }
        }

        return captureSet;
    }

    static boolean isCenterSquare(Location square) {
        int centerMin = BOARD_SIZE / 2 - 1;
        int centerMax = BOARD_SIZE / 2;
        return square.getColumn() >= centerMin && square.getColumn() <= centerMax
                && square.getRow() >= centerMin && square.getRow() <= centerMax;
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
