package view;

import domain.GameResult;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GameOverDialogTest {

    @Test
    public void GameOverDialog_EnglishWhiteWins_ShowWhiteWinnerMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.WHITE_WINS);

        String expected = "Checkmate! Alice (White) wins.";
        Object actual = ((JLabel) dialog.getMessage()).getText();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_EnglishBlackWins_ShowBlackWinnerMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.BLACK_WINS);

        String expected = "Checkmate! Bob (Black) wins.";
        Object actual = ((JLabel) dialog.getMessage()).getText();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_SpanishWhiteWins_ShowSpanishMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.forLanguageTag("es"), new PlayerNames("Alice", "Bob"),
                GameResult.WHITE_WINS);

        String expected = "¡Jaque mate! Alice (Blanco) gana.";
        Object actual = ((JLabel) dialog.getMessage()).getText();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_FrenchBlackWins_ShowFrenchMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.FRENCH, new PlayerNames("Alice", "Bob"), GameResult.BLACK_WINS);

        String expected = "Échec et mat ! Bob (Noir) gagne.";
        Object actual = ((JLabel) dialog.getMessage()).getText();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_GameInProgress_ThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.IN_PROGRESS));
    }

    @Test
    public void GameOverDialog_EnglishOptions_ShowNewGameAndExit() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.WHITE_WINS);
        JButton newGame = (JButton) dialog.getOptions()[0];
        JButton exitGame = (JButton) dialog.getOptions()[1];

        assertEquals("New Game", newGame.getText());
        assertEquals("Exit Game", exitGame.getText());
    }

    @Test
    public void GameOverDialog_SpanishOptions_UseSpanishText() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.forLanguageTag("es"), new PlayerNames("Alice", "Bob"),
                GameResult.WHITE_WINS);
        JButton newGame = (JButton) dialog.getOptions()[0];
        JButton exitGame = (JButton) dialog.getOptions()[1];

        assertEquals("Nueva partida", newGame.getText());
        assertEquals("Salir del juego", exitGame.getText());
    }

    @Test
    public void GameOverDialog_FrenchOptions_UseFrenchText() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.FRENCH, new PlayerNames("Alice", "Bob"), GameResult.BLACK_WINS);
        JButton newGame = (JButton) dialog.getOptions()[0];
        JButton exitGame = (JButton) dialog.getOptions()[1];

        assertEquals("Nouvelle partie", newGame.getText());
        assertEquals("Quitter le jeu", exitGame.getText());
    }

    @Test
    public void GameOverDialog_NewGameButton_RecordsNewGameChoice() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.WHITE_WINS);

        ((JButton) dialog.getOptions()[0]).doClick();

        assertEquals("newGame", dialog.getValue());
    }

    @Test
    public void GameOverDialog_ExitButton_RecordsExitChoice() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.WHITE_WINS);

        ((JButton) dialog.getOptions()[1]).doClick();

        assertEquals("exitGame", dialog.getValue());
    }

    @Test
    public void GameOverDialog_EnglishStalemate_ShowDrawMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.DRAW_STALEMATE);

        String expected = "Stalemate! The game is a draw.";
        Object actual = ((JLabel) dialog.getMessage()).getText();

        assertEquals(expected, actual);
    }

    @Test
    public void GameOverDialog_EnglishSeventyFiveMoveDraw_ShowDrawMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"),
                GameResult.DRAW_SEVENTY_FIVE_MOVES);

        String expected = "Draw by the 75-move rule.";
        Object actual = ((JLabel) dialog.getMessage()).getText();

        assertEquals(expected, actual);
    }


    @Test
    public void GameOverDialog_FivefoldDraw_EnglishLocalizedMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"),
                GameResult.DRAW_FIVEFOLD_REPETITION);
        assertEquals("Draw — fivefold repetition.", ((JLabel) dialog.getMessage()).getText());
    }


    @Test
    public void GameOverDialog_FivefoldDraw_SpanishLocalizedMessage() {
        GameOverDialog dialog = new GameOverDialog(Locale.forLanguageTag("es"),
                new PlayerNames("Alice", "Bob"), GameResult.DRAW_FIVEFOLD_REPETITION);
        assertEquals("Tablas por repetición quíntuple.",
                ((JLabel) dialog.getMessage()).getText());
    }


    @Test
    public void GameOverDialog_FivefoldDraw_FrenchLocalizedMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.FRENCH, new PlayerNames("Alice", "Bob"),
                GameResult.DRAW_FIVEFOLD_REPETITION);
        assertEquals("Partie nulle par répétition quintuple.",
                ((JLabel) dialog.getMessage()).getText());
    }

    @Test
    public void GameOverDialog_EnglishDeadPosition_ShowDrawMessage() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"), GameResult.DRAW_DEAD_POSITION);

        String expected = "Draw! Neither player can checkmate.";
        Object actual = ((JLabel) dialog.getMessage()).getText();

        assertEquals(expected, actual);
    }

    // GOV20
    @Test
    public void GameOverDialog_EnglishHillWin_ShowsNoCheckmateText() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.ENGLISH, new PlayerNames("Alice", "Bob"),
                GameResult.WHITE_WINS_KING_OF_THE_HILL);
        assertEquals("King of the Hill! Alice (White) wins.",
                ((JLabel) dialog.getMessage()).getText());
    }

    // GOV21
    @Test
    public void GameOverDialog_SpanishHillWin_Localized() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.forLanguageTag("es"), new PlayerNames("Alice", "Bob"),
                GameResult.BLACK_WINS_KING_OF_THE_HILL);
        assertEquals("¡Rey de la colina! Bob (Negro) gana.",
                ((JLabel) dialog.getMessage()).getText());
    }

    // GOV22
    @Test
    public void GameOverDialog_FrenchHillWin_Localized() {
        GameOverDialog dialog = new GameOverDialog(
                Locale.FRENCH, new PlayerNames("Alice", "Bob"),
                GameResult.WHITE_WINS_KING_OF_THE_HILL);
        assertEquals("Roi de la colline ! Alice (Blanc) gagne.",
                ((JLabel) dialog.getMessage()).getText());
    }
}
