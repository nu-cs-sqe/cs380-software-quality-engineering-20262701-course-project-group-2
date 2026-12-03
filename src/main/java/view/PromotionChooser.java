package view;

import domain.piece.PieceColor;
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
        this(locale, PieceColor.WHITE);
    }

    PromotionChooser(Locale locale, PieceColor color) {
        ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
        setMessage(labels.getString("promotionPrompt"));
        setOptions(new Object[] {
                createOptionButton(labels, "promotionQueen", PieceType.QUEEN, color),
                createOptionButton(labels, "promotionRook", PieceType.ROOK, color),
                createOptionButton(labels, "promotionBishop", PieceType.BISHOP, color),
                createOptionButton(labels, "promotionKnight", PieceType.KNIGHT, color)
        });
    }

    private JButton createOptionButton(ResourceBundle labels, String key,
                                       PieceType type, PieceColor color) {
        JButton button = new JButton(labels.getString(key));
        button.setIcon(loadPieceIcon(type, color));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.addActionListener(event -> setValue(type));
        return button;
    }

    private ImageIcon loadPieceIcon(PieceType type, PieceColor color) {
        String imagePath = "/images/" + color.name().toLowerCase(Locale.ROOT)
                + "_" + type.name().toLowerCase(Locale.ROOT) + ".png";
        ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource(imagePath)));
        Image image = icon.getImage().getScaledInstance(
                PIECE_ICON_SIZE, PIECE_ICON_SIZE, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }
}