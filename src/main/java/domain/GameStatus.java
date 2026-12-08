package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.util.ArrayList;
import java.util.List;

import static domain.piece.PieceType.BISHOP;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.KNIGHT;

final class GameStatus {
    private static final int BOARD_SIZE = 8;

    private final GameHistory history;
    private final GameMode mode;
    private final MoveGenerator moveGenerator;

    GameStatus(GameHistory history, GameMode mode, MoveGenerator moveGenerator) {
        this.history = history;
        this.mode = mode;
        this.moveGenerator = moveGenerator;
    }

    boolean isCheckmate(Piece[][] snapshot, PieceColor color) {
        return moveGenerator.isInCheck(snapshot, color) && !hasPlayableMove(snapshot, color);
    }

    boolean isStalemate(Piece[][] snapshot, PieceColor color) {
        return !moveGenerator.isInCheck(snapshot, color) && !hasPlayableMove(snapshot, color);
    }

    boolean isDeadPosition(Piece[][] snapshot) {
        List<Piece> nonKingPieces = findNonKingPieces(snapshot);
        if (nonKingPieces.size() == 1) {
            PieceType type = nonKingPieces.get(0).getType();
            return type == KNIGHT || type == BISHOP;
        }
        return nonKingPieces.isEmpty() || onlySameSquareColorBishops(snapshot);
    }

    GameResult getResult(Piece[][] snapshot, PieceColor color) {
        if (isCheckmate(snapshot, color)) {
            return color == PieceColor.WHITE ? GameResult.BLACK_WINS : GameResult.WHITE_WINS;
        }
        return checkDraw(snapshot, color);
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

    private GameResult checkDraw(Piece[][] snapshot, PieceColor color) {
        if (isStalemate(snapshot, color)) {
            return GameResult.DRAW_STALEMATE;
        }
        if (history.isFivefoldRepetition()) {
            return GameResult.DRAW_FIVEFOLD_REPETITION;
        }
        if (mode == GameMode.CLASSIC && isDeadPosition(snapshot)) {
            return GameResult.DRAW_DEAD_POSITION;
        }
        if (history.isSeventyFiveMoveDraw()) {
            return GameResult.DRAW_SEVENTY_FIVE_MOVES;
        }
        return GameResult.IN_PROGRESS;
    }

    private boolean hasPlayableMove(Piece[][] snapshot, PieceColor color) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = snapshot[row][column];

                if (piece == null || piece.getColor() != color) {
                    continue;
                }

                Location from = new Location(column, row);

                for (Location to : moveGenerator.getLegalMovesWithSpecialMovesConsidered(
                        snapshot, from)) {
                    if (!moveGenerator.isInCheck(
                            moveGenerator.simulateMove(snapshot, from, to), color)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static List<Piece> findNonKingPieces(Piece[][] snapshot) {
        List<Piece> nonKingPieces = new ArrayList<>();

        for (Piece[] row : snapshot) {
            for (Piece piece : row) {
                if (piece != null && piece.getType() != KING) {
                    nonKingPieces.add(piece);
                }
            }
        }

        return nonKingPieces;
    }
}
