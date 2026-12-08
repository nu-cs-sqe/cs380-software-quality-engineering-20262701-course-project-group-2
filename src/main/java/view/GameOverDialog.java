package view;

import domain.GameResult;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

final class GameOverDialog extends JOptionPane {
    private static final Color BACKGROUND_COLOR = new Color(104, 76, 150);
    private static final int MESSAGE_FONT_SIZE = 20;
    private static final int BUTTON_FONT_SIZE = 18;
    private static final int MESSAGE_PADDING = 20;
    private static final String FONT_NAME = "Arial";
    private static final String NEW_GAME_OPTION = "newGame";
    private static final String EXIT_GAME_OPTION = "exitGame";

    private final Locale locale;

    GameOverDialog(Locale locale, String whitePlayerName, String blackPlayerName,
                   GameResult result) {
        this.locale = locale;
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        JLabel message = new JLabel(messageFor(labels, whitePlayerName, blackPlayerName, result));
        message.setFont(new Font(FONT_NAME, Font.BOLD, MESSAGE_FONT_SIZE));
        message.setForeground(Color.WHITE);
        message.setBackground(BACKGROUND_COLOR);
        message.setOpaque(true);
        message.setBorder(BorderFactory.createEmptyBorder(
                MESSAGE_PADDING, MESSAGE_PADDING, MESSAGE_PADDING, MESSAGE_PADDING));
        setMessage(message);
        setMessageType(PLAIN_MESSAGE);
        setBackground(BACKGROUND_COLOR);
        setOptions(new Object[] {
                createButton(labels.getString("newGameButton"), NEW_GAME_OPTION),
                createButton(labels.getString("exitGameButton"), EXIT_GAME_OPTION)
        });
    }

    void showDialog(Component parent, Runnable onNewGame, Runnable onExit) {
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        JDialog dialog = createDialog(parent, labels.getString("gameOverTitle"));
        matchBackground(dialog.getContentPane());
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setResizable(false);
        dialog.setVisible(true);
        dialog.dispose();
        if (NEW_GAME_OPTION.equals(getValue())) {
            onNewGame.run();
        } else {
            onExit.run();
        }
    }

    private static void matchBackground(Component component) {
        if (component instanceof JPanel) {
            component.setBackground(BACKGROUND_COLOR);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                matchBackground(child);
            }
        }
    }

    private JButton createButton(String label, String option) {
        JButton button = new JButton(label);
        button.setFont(new Font(FONT_NAME, Font.BOLD, BUTTON_FONT_SIZE));
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2, true));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> setValue(option));
        return button;
    }

    private static String messageFor(ResourceBundle labels, String whitePlayerName,
                                     String blackPlayerName, GameResult result) {
        switch (result) {
            case WHITE_WINS:
                return MessageFormat.format(labels.getString("whiteWins"), whitePlayerName);
            case BLACK_WINS:
                return MessageFormat.format(labels.getString("blackWins"), blackPlayerName);
            case WHITE_WINS_KING_OF_THE_HILL:
                return MessageFormat.format(
                        labels.getString("whiteWinsKingOfTheHill"), whitePlayerName);
            case BLACK_WINS_KING_OF_THE_HILL:
                return MessageFormat.format(
                        labels.getString("blackWinsKingOfTheHill"), blackPlayerName);
            case DRAW_STALEMATE:
                return labels.getString("drawStalemate");
            case DRAW_FIVEFOLD_REPETITION:
                return labels.getString("drawFivefoldRepetition");
            case DRAW_DEAD_POSITION:
                return labels.getString("drawDeadPosition");
            case DRAW_SEVENTY_FIVE_MOVES:
                return labels.getString("drawSeventyFiveMoves");
            default:
                throw new IllegalArgumentException("Game is not over: " + result);
        }
    }
}
