package domain.board;

import domain.Board;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Queen;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class BoardPromotionTest {

    // PPB1
    @Test
    public void ReplacePiece_FirstSquare_StoreWhiteQueen() {
        Board board = new Board();
        Location location = new Location(0, 0);
        board.movePiece(new Location(0, 6), location);

        board.replacePiece(location, new Queen(PieceColor.WHITE));

        Piece actual = board.getSnapshot()[0][0];
        assertEquals(PieceType.QUEEN, actual.getType());
        assertEquals(PieceColor.WHITE, actual.getColor());
    }

    // PPB2
    @Test
    public void ReplacePiece_LastSquare_StoreBlackRook() {
        Board board = new Board();
        Location location = new Location(7, 7);
        board.movePiece(new Location(7, 1), location);

        board.replacePiece(location, new Rook(PieceColor.BLACK));

        Piece actual = board.getSnapshot()[7][7];
        assertEquals(PieceType.ROOK, actual.getType());
        assertEquals(PieceColor.BLACK, actual.getColor());
    }

    // PPB3
    @Test
    public void ReplacePiece_OccupiedSquare_PreservePieceCount() {
        Board board = new Board();
        Location location = new Location(0, 0);
        board.movePiece(new Location(0, 6), location);
        int expected = countPieces(board.getSnapshot());
        assertEquals(31, expected);

        board.replacePiece(location, new Queen(PieceColor.WHITE));

        int actual = countPieces(board.getSnapshot());
        assertEquals(expected, actual);
    }

    // PPB4
    @Test
    public void ReplacePiece_OneSquare_PreserveOtherSquares() {
        Board board = new Board();
        Location location = new Location(7, 0);
        board.movePiece(new Location(7, 6), location);
        Piece[][] expected = board.getSnapshot();

        board.replacePiece(location, new Queen(PieceColor.WHITE));

        Piece[][] actual = board.getSnapshot();
        for (int row = 0; row < expected.length; row++) {
            for (int column = 0; column < expected[row].length; column++) {
                if (row == location.getRow() && column == location.getColumn()) {
                    assertEquals(PieceType.QUEEN, actual[row][column].getType());
                    assertEquals(PieceColor.WHITE, actual[row][column].getColor());
                } else {
                    assertPieceUnchanged(expected[row][column], actual[row][column]);
                }
            }
        }
    }

    private int countPieces(Piece[][] snapshot) {
        int count = 0;
        for (Piece[] row : snapshot) {
            for (Piece piece : row) {
                if (piece != null) {
                    count++;
                }
            }
        }
        return count;
    }

    private void assertPieceUnchanged(Piece expected, Piece actual) {
        if (expected == null) {
            assertNull(actual);
        } else {
            assertEquals(expected.getType(), actual.getType());
            assertEquals(expected.getColor(), actual.getColor());
        }
    }
}
