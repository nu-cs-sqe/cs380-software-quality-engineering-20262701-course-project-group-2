package view;

import domain.GameResult;
import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GameOverDialogTest {

    @Test
    public void GameOverDialog_EnglishWhiteWins_ShowWhiteWinnerMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, "Alice", "Bob", GameResult.WHITE_WINS);

        String expected = "Checkmate! Alice (White) wins.";
        Object actual = dialog.getMessage();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_EnglishBlackWins_ShowBlackWinnerMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, "Alice", "Bob", GameResult.BLACK_WINS);

        String expected = "Checkmate! Bob (Black) wins.";
        Object actual = dialog.getMessage();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_SpanishWhiteWins_ShowSpanishMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.forLanguageTag("es"), "Alice", "Bob", GameResult.WHITE_WINS);

        String expected = "¡Jaque mate! Alice (Blanco) gana.";
        Object actual = dialog.getMessage();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_FrenchBlackWins_ShowFrenchMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.FRENCH, "Alice", "Bob", GameResult.BLACK_WINS);

        String expected = "Échec et mat ! Bob (Noir) gagne.";
        Object actual = dialog.getMessage();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_GameInProgress_ThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new GameOverDialog(
                Locale.ENGLISH, "Alice", "Bob", GameResult.IN_PROGRESS));
    }

    @Test
    public void GameOverDialog_EnglishStalemate_ShowDrawMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, "Alice", "Bob", GameResult.DRAW_STALEMATE);

        String expected = "Stalemate! The game is a draw.";
        Object actual = dialog.getMessage();

        assertEquals(expected, actual);
    }
}
