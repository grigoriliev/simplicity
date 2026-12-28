package eu.ideya.simplicity;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.ListResourceBundle;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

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

	private static class RecordingText extends I18n {
		final List<String> calls = new ArrayList<>();

		@Override
		protected ResourceBundle getBundle(String name, Locale locale) {
			calls.add(name + ":" + locale);
			return super.getBundle("i18n.Labels", locale);
		}
	}

	@Test
	public void firstAssignmentAlsoResolvesDuringLazyLocaleInitialization() {
		RecordingText recording = new RecordingText();
		recording.setLabelsBundle("labels");
		assertEquals(List.of("labels:en_US", "labels:en_US"), recording.calls);
	}

	@Test
	public void explicitLocaleAvoidsLazyLookupAndRefreshUsesHookInCategoryOrder() {
		RecordingText recording = new RecordingText();
		recording.setCurrentLocale("de", "DE");
		recording.setLogsBundle("logs");
		recording.setMessagesBundle("messages");
		recording.setErrorsBundle("errors");
		recording.setMenusBundle("menus");
		recording.setLabelsBundle("labels");
		recording.setButtonsBundle("buttons");
		assertEquals(
			List.of(
				"logs:de_DE",
				"messages:de_DE",
				"errors:de_DE",
				"menus:de_DE",
				"labels:de_DE",
				"buttons:de_DE"
			),
			recording.calls
		);

		recording.calls.clear();
		recording.setCurrentLocale("en", "US");
		assertEquals(
			List.of(
				"buttons:en_US",
				"labels:en_US",
				"menus:en_US",
				"errors:en_US",
				"messages:en_US",
				"logs:en_US"
			),
			recording.calls
		);
	}

	@Test
	public void constructionValidatesResolverAndOverridesControlDelegation() {
		assertThrows(NullPointerException.class, () -> new I18n(null));
		List<String> calls = new ArrayList<>();
		I18n custom = new I18n((name, locale) -> {
			calls.add(name);
			return ResourceBundle.getBundle(name, locale);
		}) {
			@Override
			protected ResourceBundle getBundle(String name, Locale locale) {
				if(name.equals("local")) return ResourceBundle.getBundle("i18n.Labels", locale);
				return super.getBundle(name, locale);
			}
		};
		assertEquals(List.of(), calls);
		custom.setLabelsBundle("local");
		custom.setMessagesBundle("i18n.Messages");
		custom.setCurrentLocale("de", "DE");
		assertEquals("Speichern", custom.getLabel("save"));
		assertEquals(List.of("i18n.Messages", "i18n.Messages"), calls);
	}

	private static ResourceBundle bundle(String value) {
		return new ListResourceBundle() {
			@Override
			protected Object[][] getContents() {
				return new Object[][] {
					{"key", value}, {"amount", "Total {0,number}"}, {"broken", "{"}
				};
			}
		};
	}

	@Test
	public void resolverReceivesEachSourceAndLocaleExceptClearedSources() {
		List<String> calls = new ArrayList<>();
		I18n custom = new I18n((name, locale) -> {
			calls.add(name);
			return bundle(name + ":" + locale);
		});
		configureSources(custom);
		assertSources(custom, "en_US");
		custom.setCurrentLocale("de", "DE");
		assertSources(custom, "de_DE");
		assertEquals("Total {0,number}", custom.getMessage("amount"));
		assertEquals("Total 1,5", custom.getMessage("amount", 1.5));
		assertThrows(IllegalArgumentException.class, () -> custom.getMessage("broken", 1));

		calls.clear();
		custom.setLabelsBundle(null);
		custom.setCurrentLocale("en", "US");
		assertEquals(List.of("buttons", "menus", "errors", "messages", "logs"), calls);
		assertThrows(NullPointerException.class, () -> custom.getLabel("key"));
	}

	private static void assertSources(I18n custom, String locale) {
		assertEquals("buttons:" + locale, custom.getButtonLabel("key"));
		assertEquals("labels:" + locale, custom.getLabel("key"));
		assertEquals("menus:" + locale, custom.getMenuLabel("key"));
		assertEquals("errors:" + locale, custom.getError("key"));
		assertEquals("messages:" + locale, custom.getMessage("key"));
		assertEquals("logs:" + locale, custom.getLogMessage("key"));
	}

	@Test
	public void resolverFailuresPropagateUnchanged() {
		MissingResourceException failure = new MissingResourceException("missing", "source", "");
		I18n custom = new I18n((name, locale) -> {
			if(name.equals("missing") || locale.equals(Locale.GERMANY)) throw failure;
			return bundle(name);
		});
		assertSame(
			failure,
			assertThrows(MissingResourceException.class, () -> custom.setLabelsBundle("missing"))
		);
		custom.setLabelsBundle("present");
		assertSame(
			failure,
			assertThrows(MissingResourceException.class, () -> custom.setCurrentLocale("de", "DE"))
		);
	}

	private static void configureSources(I18n custom) {
		custom.setButtonsBundle("buttons");
		custom.setLabelsBundle("labels");
		custom.setMenusBundle("menus");
		custom.setErrorsBundle("errors");
		custom.setMessagesBundle("messages");
		custom.setLogsBundle("logs");
	}

	@Test
	public void failedRefreshPreservesAllSourcesAndFormattingUntilRetry() {
		List<String> calls = new ArrayList<>();
		IllegalStateException failure = new IllegalStateException();
		I18n custom = new I18n((name, locale) -> {
			if(locale.equals(Locale.GERMANY)) {
				calls.add(name);
				if(name.equals("logs") && calls.size() == 6) throw failure;
			}
			return bundle(name + ":" + locale);
		});
		configureSources(custom);
		assertSame(
			failure,
			assertThrows(IllegalStateException.class, () -> custom.setCurrentLocale("de", "DE"))
		);
		assertEquals(List.of("buttons", "labels", "menus", "errors", "messages", "logs"), calls);
		assertAll(
			() -> assertEquals(Locale.US, custom.getCurrentLocale()),
			() -> assertSources(custom, "en_US"),
			() -> assertEquals("Total 1.5", custom.getMessage("amount", 1.5))
		);

		custom.setCurrentLocale("de", "DE");
		assertEquals(Locale.GERMANY, custom.getCurrentLocale());
		assertSources(custom, "de_DE");
		assertEquals("Total 1,5", custom.getMessage("amount", 1.5));
	}

	@Test
	public void overrideSeesCommittedLocaleDuringRefresh() {
		I18n custom = new I18n() {
			@Override
			protected ResourceBundle getBundle(String name, Locale locale) {
				return bundle(getCurrentLocale() + " to " + locale);
			}
		};
		custom.setLabelsBundle("labels");
		custom.setCurrentLocale("de", "DE");
		assertEquals("en_US to de_DE", custom.getLabel("key"));
		assertEquals(Locale.GERMANY, custom.getCurrentLocale());
	}

	@Test
	public void failedReplacementsKeepOriginalNamesAndBundles() {
		IllegalStateException failure = new IllegalStateException();
		I18n custom = new I18n((name, locale) -> {
			if(name.equals("bad")) throw failure;
			return bundle(name + ":" + locale);
		});
		configureSources(custom);
		assertSame(
			failure, assertThrows(IllegalStateException.class, () -> custom.setButtonsBundle("bad"))
		);
		assertSame(
			failure, assertThrows(IllegalStateException.class, () -> custom.setLabelsBundle("bad"))
		);
		assertSame(
			failure, assertThrows(IllegalStateException.class, () -> custom.setMenusBundle("bad"))
		);
		assertSame(
			failure, assertThrows(IllegalStateException.class, () -> custom.setErrorsBundle("bad"))
		);
		assertSame(
			failure,
			assertThrows(IllegalStateException.class, () -> custom.setMessagesBundle("bad"))
		);
		assertSame(
			failure, assertThrows(IllegalStateException.class, () -> custom.setLogsBundle("bad"))
		);
		assertSources(custom, "en_US");
		custom.setCurrentLocale("de", "DE");
		assertSources(custom, "de_DE");
	}

	@Test
	public void failedFirstAssignmentLeavesLabelsUnconfigured() {
		for(int failAt : List.of(1, 2)) {
			List<String> calls = new ArrayList<>();
			IllegalStateException failure = new IllegalStateException();
			I18n custom = new I18n((name, locale) -> {
				calls.add(name);
				if(calls.size() == failAt) throw failure;
				return bundle(name + ":" + locale);
			});
			assertSame(
				failure,
				assertThrows(IllegalStateException.class, () -> custom.setLabelsBundle("bad"))
			);
			assertEquals(Locale.US, custom.getCurrentLocale());
			assertThrows(NullPointerException.class, () -> custom.getLabel("key"));
			custom.setCurrentLocale("de", "DE");
			assertEquals(failAt, calls.size());
			custom.setLabelsBundle("labels");
			assertEquals("labels:de_DE", custom.getLabel("key"));
		}
	}
}
