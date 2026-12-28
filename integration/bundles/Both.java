package driver;

import java.util.Locale;

public class Both {
	public static void main(String[] args) {
		Locale original = Locale.getDefault();
		try {
			Locale.setDefault(Locale.US);
			alpha.Text first = new alpha.Text();
			beta.Text second = new beta.Text();
			first.setCurrentLocale("de", "DE");
			if(
				!first.getLabel("key").equals("alpha-de") ||
				!second.getLabel("key").equals("beta-root")
			) {
				throw new AssertionError("Consumers did not keep independent bundles");
			}
		} finally {
			Locale.setDefault(original);
		}
	}
}
