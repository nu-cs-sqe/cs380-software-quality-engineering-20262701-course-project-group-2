package view;

import domain.GameResult;
import java.awt.Component;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.JDialog;
import javax.swing.JOptionPane;

final class GameOverDialog extends JOptionPane {
    private final Locale locale;

    GameOverDialog(Locale locale, String whitePlayerName, String blackPlayerName,
                   GameResult result) {
        this.locale = locale;
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        setMessage(messageFor(labels, whitePlayerName, blackPlayerName, result));
    }

    void showDialog(Component parent) {
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        JDialog dialog = createDialog(parent, labels.getString("gameOverTitle"));
        dialog.setVisible(true);
        dialog.dispose();
    }

    private static String messageFor(ResourceBundle labels, String whitePlayerName,
                                     String blackPlayerName, GameResult result) {
        switch (result) {
            case WHITE_WINS:
                return MessageFormat.format(labels.getString("whiteWins"), whitePlayerName);
            case BLACK_WINS:
                return MessageFormat.format(labels.getString("blackWins"), blackPlayerName);
            case DRAW_STALEMATE:
                return labels.getString("drawStalemate");
            default:
                throw new IllegalArgumentException("Game is not over: " + result);
        }
    }
}
