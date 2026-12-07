package view;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WelcomeViewTest {

    @Test
    public void GetSupportedLocales_FromResourceBundle_ReturnConfiguredLocales() {
        List<Locale> expected = List.of(
                Locale.ENGLISH,
                Locale.forLanguageTag("es"),
                Locale.FRENCH
        );

        assertEquals(expected, WelcomeView.getSupportedLocales());
    }

    @Test
    public void ModeLabels_AreAvailableInAllSupportedLocales() {
        for (Locale locale : WelcomeView.getSupportedLocales()) {
            ResourceBundle labels = ResourceBundle.getBundle("labels", locale);
            org.junit.jupiter.api.Assertions.assertFalse(
                    labels.getString("gameModeLabel").isBlank());
            org.junit.jupiter.api.Assertions.assertFalse(
                    labels.getString("classicMode").isBlank());
            org.junit.jupiter.api.Assertions.assertFalse(
                    labels.getString("kingOfTheHillMode").isBlank());
        }
    }
}
