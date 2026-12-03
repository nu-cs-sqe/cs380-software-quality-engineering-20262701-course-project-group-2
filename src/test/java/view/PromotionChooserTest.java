package view;

import domain.piece.PieceColor;
import domain.piece.PieceType;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.swing.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PromotionChooserTest {

    // PPV4
    @Test
    public void PromotionChooser_OfferFourLocalizedPieceChoices() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PromotionChooser chooser = new PromotionChooser(Locale.FRENCH);
            assertEquals("Choisissez une pièce pour votre pion.", chooser.getMessage());
            Object[] options = chooser.getOptions();
            assertEquals(4, options.length);
            final Map<PieceType, String> expected = Map.of(
                    PieceType.QUEEN, "Dame",
                    PieceType.ROOK, "Tour",
                    PieceType.BISHOP, "Fou",
                    PieceType.KNIGHT, "Cavalier"
            );
            Map<PieceType, String> actual = new HashMap<>();
            for (Object option : options) {
                JButton button = (JButton) option;
                assertTrue(button.isEnabled());
                button.doClick(0);
                actual.put((PieceType) chooser.getValue(), button.getText());
            }
            assertEquals(expected, actual);
        });
    }

    // PPV20
    @Test
    public void PromotionChooser_WhitePawn_ShowCorrespondingIconsAboveLabels() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PromotionChooser chooser = new PromotionChooser(Locale.ENGLISH);
            Map<PieceType, String> expectedImages = Map.of(
                    PieceType.QUEEN, "/images/white_queen.png",
                    PieceType.ROOK, "/images/white_rook.png",
                    PieceType.BISHOP, "/images/white_bishop.png",
                    PieceType.KNIGHT, "/images/white_knight.png"
            );
            assertOptionIcons(chooser, expectedImages);
        });
    }

    // PPV21
    @Test
    public void PromotionChooser_BlackPawn_ShowCorrespondingIconsAboveLabels() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PromotionChooser chooser = new PromotionChooser(Locale.FRENCH, PieceColor.BLACK);
            Map<PieceType, String> expectedImages = Map.of(
                    PieceType.QUEEN, "/images/black_queen.png",
                    PieceType.ROOK, "/images/black_rook.png",
                    PieceType.BISHOP, "/images/black_bishop.png",
                    PieceType.KNIGHT, "/images/black_knight.png"
            );
            assertOptionIcons(chooser, expectedImages);
        });
    }

    private void assertOptionIcons(PromotionChooser chooser,
                                   Map<PieceType, String> expectedImages) {
        final Set<PieceType> actualTypes = EnumSet.noneOf(PieceType.class);
        Object[] options = chooser.getOptions();
        assertEquals(expectedImages.size(), options.length);
        for (Object option : options) {
            JButton button = (JButton) option;
            button.doClick(0);
            PieceType type = (PieceType) chooser.getValue();
            actualTypes.add(type);
            Icon icon = button.getIcon();
            assertNotNull(icon, type + " should have an icon");
            assertEquals(64, icon.getIconWidth());
            assertEquals(64, icon.getIconHeight());
            assertEquals(SwingConstants.CENTER, button.getHorizontalTextPosition());
            assertEquals(SwingConstants.BOTTOM, button.getVerticalTextPosition());
            ImageIcon expected = new ImageIcon(Objects.requireNonNull(getClass().getResource(expectedImages.get(type))));
            expected.setImage(expected.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH));
            assertArrayEquals(iconPixels(expected), iconPixels(icon), type + " icon");
        }
        assertEquals(expectedImages.keySet(), actualTypes);
    }

    private int[] iconPixels(Icon icon) {
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            icon.paintIcon(null, graphics, 0, 0);
        } finally {
            graphics.dispose();
        }
        return image.getRGB(0, 0, width, height, null, 0, width);
    }
}