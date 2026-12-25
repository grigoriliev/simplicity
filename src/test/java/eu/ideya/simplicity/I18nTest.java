package eu.ideya.simplicity;

import java.util.Locale;
import java.util.MissingResourceException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class I18nTest {
	private final I18n text = new I18n();

	@Test
	public void firstAccessDefaultsToUsEnglish() {
		assertEquals(Locale.US, text.getCurrentLocale());
	}

	@Test
	public void switchingLanguagesRefreshesLabelsAndMenus() {
		text.setLabelsBundle("i18n.Labels");
		text.setMenusBundle("i18n.Menus");
		assertEquals("Save", text.getLabel("save"));
		assertEquals("File", text.getMenuLabel("file"));

		text.setCurrentLocale("de", "DE");

		assertEquals("Speichern", text.getLabel("save"));
		assertEquals("Datei", text.getMenuLabel("file"));
	}

	@Test
	public void sharedKeyResolvesIndependentlyByCategory() {
		text.setLabelsBundle("i18n.Labels");
		text.setMessagesBundle("i18n.Messages");

		assertEquals("Save", text.getLabel("save"));
		assertEquals("Saved", text.getMessage("save"));
	}

	@Test
	public void missingBundleFailsOnAssignment() {
		assertThrows(MissingResourceException.class, () -> text.setLabelsBundle("i18n.Absent"));
	}

	@Test
	public void missingKeyFailsOnLookup() {
		text.setLabelsBundle("i18n.Labels");

		assertThrows(MissingResourceException.class, () -> text.getLabel("absent"));
	}

	@Test
	public void clearingLabelsRemovesThePreviousSource() {
		text.setLabelsBundle("i18n.Labels");
		assertEquals("Save", text.getLabel("save"));
		text.setLabelsBundle(null);

		assertThrows(NullPointerException.class, () -> text.getLabel("save"));
	}

	@Test
	public void numberFormattingUsesTheSelectedLocaleOnlyWhenArgumentsAreSupplied() {
		text.setCurrentLocale("de", "DE");
		text.setLabelsBundle("i18n.Labels");

		assertEquals("DE {0,number}", text.getLabel("amount"));
		assertEquals("DE 1,5", text.getLabel("amount", 1.5));
	}

	@Test
	public void malformedPatternFailsWhenFormatted() {
		text.setLabelsBundle("i18n.Labels");
		assertEquals("{", text.getLabel("broken"));

		assertThrows(IllegalArgumentException.class, () -> text.getLabel("broken", 1));
	}
}
