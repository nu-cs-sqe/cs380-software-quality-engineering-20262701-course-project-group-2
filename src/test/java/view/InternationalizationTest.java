package view;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Isolated
public class InternationalizationTest {

    @Test
    public void ResourceBundle_EnglishLocale_ReturnEnglishWelcomeMessage() {
        ResourceBundle labels = ResourceBundle.getBundle(
                "labels",
                Locale.ENGLISH
        );

        assertEquals(
                "Welcome to our Chess Game!",
                labels.getString("welcomeMessage")
        );
    }

    @Test
    public void ResourceBundle_SpanishLocale_ReturnSpanishWelcomeMessage() {
        ResourceBundle labels = ResourceBundle.getBundle(
                "labels",
                Locale.forLanguageTag("es")
        );

        assertEquals(
                "¡Bienvenido a nuestro juego de ajedrez!",
                labels.getString("welcomeMessage")
        );
    }

    @Test
    public void ResourceBundle_FrenchLocale_ReturnFrenchWelcomeMessage() {
        ResourceBundle labels = ResourceBundle.getBundle(
                "labels",
                Locale.FRENCH
        );

        assertEquals(
                "Bienvenue dans notre jeu d'échecs !",
                labels.getString("welcomeMessage")
        );
    }

    @Test
    public void ResourceBundle_EnglishDynamicMessage_FormatPlayerNameError() {
        ResourceBundle labels = ResourceBundle.getBundle(
                "labels",
                Locale.ENGLISH
        );

        String actual = MessageFormat.format(
                labels.getString("player1NameTooLong"),
                30
        );

        assertEquals(
                "Player 1's name cannot exceed 30 characters.",
                actual
        );
    }

    // PPV1
    @Test
    public void ResourceBundle_EnglishLocale_ReturnPromotionMessages() {
        final Locale previousDefault = Locale.getDefault();
        final Locale previousDisplay = Locale.getDefault(Locale.Category.DISPLAY);
        final Locale previousFormat = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.ENGLISH);
            ResourceBundle labels = ResourceBundle.getBundle("labels", Locale.ENGLISH);

            assertEquals("Pawn Promotion", labels.getString("promotionTitle"));
            assertEquals("Choose a piece for your pawn.", labels.getString("promotionPrompt"));
            assertEquals("Queen", labels.getString("promotionQueen"));
            assertEquals("Rook", labels.getString("promotionRook"));
            assertEquals("Bishop", labels.getString("promotionBishop"));
            assertEquals("Knight", labels.getString("promotionKnight"));
        } finally {
            Locale.setDefault(previousDefault);
            Locale.setDefault(Locale.Category.DISPLAY, previousDisplay);
            Locale.setDefault(Locale.Category.FORMAT, previousFormat);
        }
    }

    // PPV2
    @Test
    public void ResourceBundle_SpanishLocale_ReturnPromotionMessages() {
        ResourceBundle labels = ResourceBundle.getBundle("labels", Locale.forLanguageTag("es"));

        assertEquals("Promoción de peón", labels.getString("promotionTitle"));
        assertEquals("Elige una pieza para tu peón.", labels.getString("promotionPrompt"));
        assertEquals("Dama", labels.getString("promotionQueen"));
        assertEquals("Torre", labels.getString("promotionRook"));
        assertEquals("Alfil", labels.getString("promotionBishop"));
        assertEquals("Caballo", labels.getString("promotionKnight"));
    }

    // PPV3
    @Test
    public void ResourceBundle_FrenchLocale_ReturnPromotionMessages() {
        ResourceBundle labels = ResourceBundle.getBundle("labels", Locale.FRENCH);

        assertEquals("Promotion du pion", labels.getString("promotionTitle"));
        assertEquals("Choisissez une pièce pour votre pion.", labels.getString("promotionPrompt"));
        assertEquals("Dame", labels.getString("promotionQueen"));
        assertEquals("Tour", labels.getString("promotionRook"));
        assertEquals("Fou", labels.getString("promotionBishop"));
        assertEquals("Cavalier", labels.getString("promotionKnight"));
    }

    // PPV19
    @Test
    public void ResourceBundle_EnglishWithFrenchJvmDefault_ReturnEnglishPromotionMessages() {
        final Locale previousDefault = Locale.getDefault();
        final Locale previousDisplay = Locale.getDefault(Locale.Category.DISPLAY);
        final Locale previousFormat = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.FRENCH);
            ResourceBundle.clearCache();
            ResourceBundle labels = ResourceBundle.getBundle("labels", Locale.ENGLISH);

            assertEquals("Pawn Promotion", labels.getString("promotionTitle"));
            assertEquals("Choose a piece for your pawn.", labels.getString("promotionPrompt"));
            assertEquals("Queen", labels.getString("promotionQueen"));
            assertEquals("Rook", labels.getString("promotionRook"));
            assertEquals("Bishop", labels.getString("promotionBishop"));
            assertEquals("Knight", labels.getString("promotionKnight"));
        } finally {
            Locale.setDefault(previousDefault);
            Locale.setDefault(Locale.Category.DISPLAY, previousDisplay);
            Locale.setDefault(Locale.Category.FORMAT, previousFormat);
            ResourceBundle.clearCache();
        }
    }
}
