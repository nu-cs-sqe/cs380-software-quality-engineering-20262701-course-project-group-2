package domain;

import domain.piece.King;
import domain.piece.Piece;
import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class GameHelpersCoverageTest {
    private static final int BOARD_SIZE = 8;

    // DP10
    @Test
    public void OnlySameSquareColorBishops_KingsOnly_ReturnFalse() {
        Piece[][] snapshot = new Piece[BOARD_SIZE][BOARD_SIZE];
        snapshot[BOARD_SIZE - 1][BOARD_SIZE - 1] = new King(PieceColor.WHITE);
        snapshot[0][0] = new King(PieceColor.BLACK);

        assertFalse(GameHelpers.onlySameSquareColorBishops(snapshot));
    }
}
