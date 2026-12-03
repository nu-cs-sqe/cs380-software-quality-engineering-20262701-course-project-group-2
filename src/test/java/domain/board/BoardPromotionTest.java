package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Queen;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
