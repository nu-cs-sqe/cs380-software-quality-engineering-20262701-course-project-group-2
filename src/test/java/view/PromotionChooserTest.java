package view;

import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    // PPV11
    @Test
    public void ShowDialog_CloseRequest_RequirePieceSelection() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        AtomicBoolean remainedOpen = new AtomicBoolean();
        AtomicReference<PieceType> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            PromotionChooser chooser = new PromotionChooser(Locale.ENGLISH);
            Timer timer = new Timer(100, event -> {
                JDialog dialog = (JDialog) SwingUtilities.getWindowAncestor(chooser);
                dialog.dispatchEvent(new WindowEvent(dialog, WindowEvent.WINDOW_CLOSING));
                remainedOpen.set(dialog.isVisible());
                ((JButton) chooser.getOptions()[0]).doClick(0);
            });
            timer.setRepeats(false);
            timer.start();
            result.set(chooser.showDialog(null));
        });
        assertTrue(remainedOpen.get());
        assertEquals(PieceType.QUEEN, result.get());
    }

    // PPV12
    @Test
    public void ShowDialog_EscapeBinding_DisabledUntilChoice() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        AtomicBoolean disabled = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> {
            PromotionChooser chooser = new PromotionChooser(Locale.ENGLISH);
            Timer timer = new Timer(100, event -> {
                JDialog dialog = (JDialog) SwingUtilities.getWindowAncestor(chooser);
                KeyStroke escape = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
                Object chooserBinding = chooser.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                        .get(escape);
                Object dialogBinding = dialog.getRootPane()
                        .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(escape);
                disabled.set("none".equals(chooserBinding) && "none".equals(dialogBinding));
                ((JButton) chooser.getOptions()[3]).doClick(0);
            });
            timer.setRepeats(false);
            timer.start();
            assertEquals(PieceType.KNIGHT, chooser.showDialog(null));
        });
        assertTrue(disabled.get());
    }

    // PPV17
    @Test
    public void ShowDialog_FrenchLocale_DisplayFrenchTitleAndChoices() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        AtomicBoolean frenchDialog = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> {
            PromotionChooser chooser = new PromotionChooser(Locale.FRENCH, PieceColor.BLACK);
            Timer timer = new Timer(100, event -> {
                JDialog dialog = (JDialog) SwingUtilities.getWindowAncestor(chooser);
                Object[] options = chooser.getOptions();
                String[] names = {"Dame", "Tour", "Fou", "Cavalier"};
                boolean translated = options.length == names.length;
                for (int i = 0; i < names.length; i++) {
                    translated &= names[i].equals(((JButton) options[i]).getText());
                }
                frenchDialog.set(dialog.isVisible()
                        && "Promotion du pion".equals(dialog.getTitle())
                        && "Choisissez une pièce pour votre pion.".equals(chooser.getMessage())
                        && translated);
                ((JButton) options[3]).doClick(0);
            });
            timer.setRepeats(false);
            timer.start();
            assertEquals(PieceType.KNIGHT, chooser.showDialog(null));
        });
        assertTrue(frenchDialog.get());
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
            ImageIcon expected = new ImageIcon(
                    Objects.requireNonNull(getClass().getResource(expectedImages.get(type))));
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
