package domain.game;

import domain.GameHistory;
import domain.Location;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GameHistoryTest {

    // GH1
    @Test
    public void GetEnPassantTarget_NoMoves_ReturnNull() {
        GameHistory history = new GameHistory();
        assertNull(history.getEnPassantTarget(PieceColor.WHITE));
        assertNull(history.getEnPassantTarget(PieceColor.BLACK));
    }
}
