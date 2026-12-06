package view;

import domain.GameResult;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.JOptionPane;

final class GameOverDialog extends JOptionPane {

    GameOverDialog(Locale locale, String whitePlayerName, String blackPlayerName,
                   GameResult result) {
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        setMessage(messageFor(labels, whitePlayerName, blackPlayerName, result));
    }

    private static String messageFor(ResourceBundle labels, String whitePlayerName,
                                     String blackPlayerName, GameResult result) {
        if (result == GameResult.WHITE_WINS) {
            return MessageFormat.format(labels.getString("whiteWins"), whitePlayerName);
        }
        return MessageFormat.format(labels.getString("blackWins"), blackPlayerName);
    }
}
