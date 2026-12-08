package view;

import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.Component;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

final class PromotionChooser extends JOptionPane {
    private static final int PIECE_ICON_SIZE = 64;

    private final Locale locale;
    private final PieceColor color;

    PromotionChooser(Locale locale) {
        this(locale, PieceColor.WHITE);
    }

    PromotionChooser(Locale locale, PieceColor color) {
        this.locale = locale;
        this.color = color;
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        setMessage(labels.getString("promotionPrompt"));
        setOptions(new Object[] {
                createOptionButton(labels, "promotionQueen", PieceType.QUEEN),
                createOptionButton(labels, "promotionRook", PieceType.ROOK),
                createOptionButton(labels, "promotionBishop", PieceType.BISHOP),
                createOptionButton(labels, "promotionKnight", PieceType.KNIGHT)
        });
    }

    PieceType showDialog(Component parent) {
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        JDialog dialog = createDialog(parent, labels.getString("promotionTitle"));
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, "none");
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, "none");
        dialog.setVisible(true);
        dialog.dispose();
        return (PieceType) getValue();
    }

    private JButton createOptionButton(ResourceBundle labels, String key, PieceType type) {
        JButton button = new JButton(labels.getString(key));
        button.setIcon(loadPieceIcon(type));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.addActionListener(event -> setValue(type));
        return button;
    }

    private ImageIcon loadPieceIcon(PieceType type) {
        String imagePath = "/images/" + color.name().toLowerCase(Locale.ROOT)
                + "_" + type.name().toLowerCase(Locale.ROOT) + ".png";
        ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource(imagePath)));
        Image image = icon.getImage().getScaledInstance(
                PIECE_ICON_SIZE, PIECE_ICON_SIZE, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }
}
