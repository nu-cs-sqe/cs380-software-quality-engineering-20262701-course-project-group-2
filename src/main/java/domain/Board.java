package domain;

import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KING;

public class Board {
    private static final int BOARD_SIZE = 8;
    private static final int BLACK_PIECE_ROW = 0;
    private static final int BLACK_PAWN_ROW = 1;
    private static final int WHITE_PAWN_ROW = 6;
    private static final int WHITE_PIECE_ROW = 7;
    private static final int LEFT_ROOK_COLUMN = 0;
    private static final int LEFT_KNIGHT_COLUMN = 1;
    private static final int LEFT_BISHOP_COLUMN = 2;
    private static final int QUEEN_COLUMN = 3;
    private static final int KING_COLUMN = 4;
    private static final int RIGHT_BISHOP_COLUMN = 5;
    private static final int RIGHT_KNIGHT_COLUMN = 6;
    private static final int RIGHT_ROOK_COLUMN = 7;

    private final Piece[][] pieces;

    public Board() {
        pieces = new Piece[BOARD_SIZE][BOARD_SIZE];
        initializeBoard();
    }

    public Board(Board other) {
        pieces = other.getSnapshot();
    }

    private void initializeBoard() {
        initializePieces(BLACK, BLACK_PIECE_ROW, BLACK_PAWN_ROW);
        initializePieces(WHITE, WHITE_PIECE_ROW, WHITE_PAWN_ROW);
    }

    private void initializePieces(PieceColor color, int pieceRow, int pawnRow) {
        for (int column = 0; column < BOARD_SIZE; column++) {
            pieces[pawnRow][column] = new Pawn(color);
        }

        pieces[pieceRow][LEFT_ROOK_COLUMN] = new Rook(color);
        pieces[pieceRow][LEFT_KNIGHT_COLUMN] = new Knight(color);
        pieces[pieceRow][LEFT_BISHOP_COLUMN] = new Bishop(color);
        pieces[pieceRow][QUEEN_COLUMN] = new Queen(color);
        pieces[pieceRow][KING_COLUMN] = new King(color);
        pieces[pieceRow][RIGHT_BISHOP_COLUMN] = new Bishop(color);
        pieces[pieceRow][RIGHT_KNIGHT_COLUMN] = new Knight(color);
        pieces[pieceRow][RIGHT_ROOK_COLUMN] = new Rook(color);
    }

    public Piece[][] getSnapshot() {
        Piece[][] snapshot = new Piece[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                if (pieces[row][column] != null) {
                    snapshot[row][column] = pieces[row][column].makeCopy();
                }
            }
        }
        return snapshot;
    }

    public void movePiece(Location from, Location to) {
        Piece movingPiece = pieces[from.getRow()][from.getColumn()];

        pieces[from.getRow()][from.getColumn()] = null;
        pieces[to.getRow()][to.getColumn()] = movingPiece;
    }

    public void removePiece(Location location) {
        pieces[location.getRow()][location.getColumn()] = null;
    }

    public void replacePiece(Location location, Piece replacement) {
        pieces[location.getRow()][location.getColumn()] = replacement;
    }

    static Piece[][] afterMove(Piece[][] snapshot, Location from, Location to) {
        Piece[][] moved = new Piece[BOARD_SIZE][];

        for (int row = 0; row < BOARD_SIZE; row++) {
            moved[row] = snapshot[row].clone();
        }

        moved[to.getRow()][to.getColumn()] = moved[from.getRow()][from.getColumn()];
        moved[from.getRow()][from.getColumn()] = null;
        return moved;
    }

    static Location findKing(Piece[][] boardState, PieceColor color) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = boardState[row][column];

                if (piece != null && piece.getType() == KING && piece.getColor() == color) {
                    return new Location(column, row);
                }
            }
        }

        throw new IllegalStateException("No king of " + color + " on the board");
    }

    static Piece pieceAt(Piece[][] boardState, Location location) {
        return boardState[location.getRow()][location.getColumn()];
    }

    static boolean isBlockedByFriendly(Piece[][] boardState, Piece piece, Location destination) {
        Piece destinationPiece = pieceAt(boardState, destination);
        return destinationPiece != null && destinationPiece.getColor() == piece.getColor();
    }

    static boolean isPathClear(Piece[][] boardState, Location from, Location to) {
        int columnStep = Integer.signum(to.getColumn() - from.getColumn());
        int rowStep = Integer.signum(to.getRow() - from.getRow());

        int column = from.getColumn() + columnStep;
        int row = from.getRow() + rowStep;

        while (column != to.getColumn() || row != to.getRow()) {
            if (pieceAt(boardState, new Location(column, row)) != null) {
                return false;
            }
            column += columnStep;
            row += rowStep;
        }

        return true;
    }
}
