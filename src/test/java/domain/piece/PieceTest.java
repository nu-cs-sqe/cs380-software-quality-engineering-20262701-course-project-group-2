package domain.piece;

import domain.Location;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PieceTest {

    // PT1
    @Test
    public void ToString_WhiteRook_ReturnColorAndType() {
        Piece piece = new TestPiece();

        String expected = "WHITE ROOK";
        String actual = piece.toString();

        assertEquals(expected, actual);
    }

    private static final class TestPiece extends Piece {

        private TestPiece() {
            super(PieceType.ROOK, PieceColor.WHITE);
        }

        @Override
        public Piece makeCopy() {
            return new TestPiece();
        }

        public Set<Location> getValidMoves(Location from) {
            return new HashSet<>();
        }

    }
}
