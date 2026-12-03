package view;

import domain.piece.PieceType;
import java.awt.Image;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

final class PromotionChooser extends JOptionPane {
    private static final int PIECE_ICON_SIZE = 64;

    PromotionChooser(Locale locale) {
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        setMessage(labels.getString("promotionPrompt"));
        setOptions(new Object[] {
                createOptionButton(labels, "promotionQueen", PieceType.QUEEN),
                createOptionButton(labels, "promotionRook", PieceType.ROOK),
                createOptionButton(labels, "promotionBishop", PieceType.BISHOP),
                createOptionButton(labels, "promotionKnight", PieceType.KNIGHT)
        });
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
        String imagePath = "/images/white_" + type.name().toLowerCase(Locale.ROOT) + ".png";
        ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource(imagePath)));
        Image image = icon.getImage().getScaledInstance(
                PIECE_ICON_SIZE, PIECE_ICON_SIZE, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }
}