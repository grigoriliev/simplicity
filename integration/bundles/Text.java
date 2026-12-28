package owner;

import eu.ideya.simplicity.I18n;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class Text extends I18n {
	private static final String BASE = "owner.internal.";

	public Text() {
		super(ResourceBundle::getBundle);
		setLabelsBundle(BASE + "Labels");
	}

	private static I18n create(String mode) {
		switch(mode) {
			case "default":
				return new I18n() {};
			case "direct":
				return new I18n() {
					protected ResourceBundle getBundle(String name, Locale locale) {
						return ResourceBundle.getBundle(name, locale);
					}
				};
			case "target":
				return new I18n() {
					protected ResourceBundle getBundle(String name, Locale locale) {
						return ResourceBundle.getBundle(name, locale, Text.class.getModule());
					}
				};
			case "reference":
				return new Text();
			case "lambda":
				return new I18n((name, locale) -> ResourceBundle.getBundle(name, locale)) {};
			case "module":
				return new I18n(
					(name, locale) -> ResourceBundle.getBundle(name, locale, Text.class.getModule())
				) {};
			default:
				throw new AssertionError(mode);
		}
	}

	private static void missing(Runnable lookup) {
		try {
			lookup.run();
			throw new AssertionError("Expected MissingResourceException");
		} catch(MissingResourceException expected) {
			// Expected for a missing key, missing bundle or inaccessible package.
		}
	}

	private static void check(String expected, String actual) {
		if(!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
	}

	public static void main(String[] args) {
		Locale original = Locale.getDefault();
		try {
			Locale.setDefault(Locale.FRANCE);
			I18n text = create(args[0]);
			if(args[0].equals("default") && Text.class.getModule().isNamed()) {
				missing(() -> text.setLabelsBundle(BASE + "Labels"));
				return;
			}
			if(!args[0].equals("reference")) text.setLabelsBundle(BASE + "Labels");
			check("en_US", text.getCurrentLocale().toString());
			check("owner-root", text.getLabel("key"));
			text.setCurrentLocale("de", "DE");
			check("owner-de", text.getLabel("key"));
			check("Total 1,5", text.getLabel("amount", 1.5));
			text.setMessagesBundle(BASE + "Fallback");
			check("owner-fr", text.getMessage("key"));
			missing(() -> text.getLabel("absent"));
			missing(() -> text.setErrorsBundle(BASE + "Absent"));
		} finally {
			Locale.setDefault(original);
		}
	}
}
