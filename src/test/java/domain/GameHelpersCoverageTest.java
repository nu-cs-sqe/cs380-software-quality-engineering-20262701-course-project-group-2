package domain;

import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Piece;
import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameHelpersCoverageTest {
    private static final int BOARD_SIZE = 8;

    // DP10
    @Test
    public void OnlySameSquareColorBishops_KingsOnly_ReturnFalse() {
        Piece[][] snapshot = new Piece[BOARD_SIZE][BOARD_SIZE];
        snapshot[BOARD_SIZE - 1][BOARD_SIZE - 1] = new King(PieceColor.WHITE);
        snapshot[0][0] = new King(PieceColor.BLACK);

        assertFalse(GameStatus.onlySameSquareColorBishops(snapshot));
    }

    // DP11
    @Test
    public void OnlySameSquareColorBishops_SameSquareColorBishops_ReturnTrue() {
        Piece[][] snapshot = new Piece[BOARD_SIZE][BOARD_SIZE];
        snapshot[BOARD_SIZE - 1][BOARD_SIZE - 1] = new King(PieceColor.WHITE);
        snapshot[BOARD_SIZE - 1][0] = new King(PieceColor.BLACK);
        snapshot[0][0] = new Bishop(PieceColor.WHITE);
        snapshot[2][2] = new Bishop(PieceColor.BLACK);

        assertTrue(GameStatus.onlySameSquareColorBishops(snapshot));
    }
}
