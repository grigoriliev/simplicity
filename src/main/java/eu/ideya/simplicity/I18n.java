/*
 *   Copyright (C) 2024 Grigor Iliev <grigor@grigoriliev.com>
 *
 *   Licensed under the Apache License, Version 2.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 */

package eu.ideya.simplicity;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.BiFunction;


/**
 * This class provides methods for managing the locale-specific
 * data of a particular UI application or library.
 * A subclass with encapsulated properties in a named module can call
 * {@code super(ResourceBundle::getBundle)} in that module so that the
 * caller-sensitive lookup runs with the resource owner's access.
 * @author Grigor Iliev
 */
public class I18n {
	private final BiFunction<String, Locale, ResourceBundle> bundleResolver;
	private Locale currentLocale = null;
	
	private ResourceBundle buttonLabels;	// buttons labels
	private ResourceBundle errors;		// errors
	private ResourceBundle labels;		// labels
	private ResourceBundle logMessages;	// log messages
	private ResourceBundle menuLabels;	// menu labels
	private ResourceBundle messages;	// messages
	
	private String buttonsBundle;
	private String errorsBundle;
	private String labelsBundle;
	private String logsBundle;
	private String menusBundle;
	private String messagesBundle;
	
	
	/** Uses standard resource bundle lookup from the Simplicity module. */
	public
	I18n() {
		this((name, locale) -> ResourceBundle.getBundle(name, locale));
	}

	/**
	 * Selects the resolver for the lifetime of this instance.
	 * Lookup begins when a bundle is assigned. Unchecked exceptions propagate
	 * to the caller of the bundle setter or locale change.
	 * @param bundleResolver Receives the base name and requested locale and
	 * returns a non-null resource bundle.
	 * @throws NullPointerException if the resolver is null
	 */
	protected
	I18n(BiFunction<String, Locale, ResourceBundle> bundleResolver) {
		this.bundleResolver = Objects.requireNonNull(bundleResolver, "bundleResolver");
	}

	/**
	 * Resolves a bundle on assignment and locale changes. Overrides can
	 * delegate to this method to use the constructor-selected resolver.
	 * @param baseName The resource bundle base name.
	 * @param locale The requested locale. During refresh,
	 * {@link #getCurrentLocale()} still returns the previous locale.
	 * @return The resolved bundle.
	 */
	protected ResourceBundle getBundle(String baseName, Locale locale) {
		return bundleResolver.apply(baseName, locale);
	}
	
	/**
	 * Sets the current locale using the specified language and country.
	 * If a bundle lookup throws, the previous locale and all bundles
	 * remain in use and the exception propagates unchanged.
	 * @param language lowercase two-letter ISO-639 code.
	 * @param country uppercase two-letter ISO-3166 code.
	 */
	public void
	setCurrentLocale(String language, String country) {
		Locale locale = new Locale(language, country);
		ResourceBundle buttons = resolve(buttonsBundle, locale);
		ResourceBundle labels = resolve(labelsBundle, locale);
		ResourceBundle menus = resolve(menusBundle, locale);
		ResourceBundle errors = resolve(errorsBundle, locale);
		ResourceBundle messages = resolve(messagesBundle, locale);
		ResourceBundle logs = resolve(logsBundle, locale);

		currentLocale = locale;
		buttonLabels = buttons;
		this.labels = labels;
		menuLabels = menus;
		this.errors = errors;
		this.messages = messages;
		logMessages = logs;
	}

	private ResourceBundle
	resolve(String baseName, Locale locale) {
		return baseName == null ? null : getBundle(baseName, locale);
	}
	
	/**
	 * Gets the current locale.
	 * @return The current locale.
	 */
	public Locale
	getCurrentLocale() {
		if(currentLocale == null) setCurrentLocale("en", "US");
		return currentLocale;
	}
	
	private ResourceBundle
	resolveAssignment(String baseName) {
		if(baseName == null) return null;

		boolean initialize = currentLocale == null;
		Locale locale = getCurrentLocale();
		// Preserve the extra lookup historically triggered by lazy locale selection.
		if(initialize) getBundle(baseName, locale);
		return getBundle(baseName, locale);
	}

	/**
	 * Sets the resource bundle that will provide the button labels.
	 * Passing {@code null} clears the category. If lookup throws, the
	 * previous name and bundle (if any) remain unchanged.
	 * @param baseName The base name of the resource bundle that will
	 * provide the button labels (a fully qualified class name).
	 */
	public void
	setButtonsBundle(String baseName) {
		buttonLabels = resolveAssignment(baseName);
		buttonsBundle = baseName;
	}
	
	/**
	 * Sets the resource bundle that will provide the common labels.
	 * Passing {@code null} clears the category. If lookup throws, the
	 * previous name and bundle (if any) remain unchanged.
	 * @param baseName The base name of the resource bundle that will
	 * provide the common labels (a fully qualified class name).
	 */
	public void
	setLabelsBundle(String baseName) {
		labels = resolveAssignment(baseName);
		labelsBundle = baseName;
	}
	
	/**
	 * Sets the resource bundle that will provide the menu labels.
	 * Passing {@code null} clears the category. If lookup throws, the
	 * previous name and bundle (if any) remain unchanged.
	 * @param baseName The base name of the resource bundle that will
	 * provide the menu labels (a fully qualified class name).
	 */
	public void
	setMenusBundle(String baseName) {
		menuLabels = resolveAssignment(baseName);
		menusBundle = baseName;
	}
	
	/**
	 * Sets the resource bundle that will provide the error messages.
	 * Passing {@code null} clears the category. If lookup throws, the
	 * previous name and bundle (if any) remain unchanged.
	 * @param baseName The base name of the resource bundle that will
	 * provide the error messages (a fully qualified class name).
	 */
	public void
	setErrorsBundle(String baseName) {
		errors = resolveAssignment(baseName);
		errorsBundle = baseName;
	}
	
	/**
	 * Sets the resource bundle that will provide the common messages.
	 * Passing {@code null} clears the category. If lookup throws, the
	 * previous name and bundle (if any) remain unchanged.
	 * @param baseName The base name of the resource bundle that will
	 * provide the common messages (a fully qualified class name).
	 */
	public void
	setMessagesBundle(String baseName) {
		messages = resolveAssignment(baseName);
		messagesBundle = baseName;
	}
	
	/**
	 * Sets the resource bundle that will provide the log messages.
	 * Passing {@code null} clears the category. If lookup throws, the
	 * previous name and bundle (if any) remain unchanged.
	 * @param baseName The base name of the resource bundle that will
	 * provide the log messages (a fully qualified class name).
	 */
	public void
	setLogsBundle(String baseName) {
		logMessages = resolveAssignment(baseName);
		logsBundle = baseName;
	}
	
	/**
	 * Gets a string for the given key from the specified resource bundle.
	 * @param key The key for the desired string.
	 * @param rb The resource bundle from which a string should be obtained.
	 * @return The string for the given key.
	 */
	private String
	getString(String key, ResourceBundle rb) {
		return rb.getString(key);
	}
	
	/**
	 * Gets a string for the given pattern and arguments from the specified resource bundle.
	 * @param pattern The pattern for the desired string.
	 * @param rb The resource bundle from which a string should be obtained.
	 * @param arguments The arguments to be used to format the string.
	 * @return The string for the given pattern and arguments.
	 */
	private String
	getString(String pattern, ResourceBundle rb, Object[] arguments) {
		MessageFormat mf = new MessageFormat("");
		mf.setLocale(getCurrentLocale());
		mf.applyPattern(getString(pattern, rb));
		return mf.format(arguments);
	}

	/**
	 * Gets a button label for the given key.
	 * @param key The key for the desired button label.
	 * @return The button label for the given key.
	 */
	public String
	getButtonLabel(String key) {
		return getString(key, buttonLabels);
	}
	
	/**
	 * Formats a button label using the specified pattern and arguments.
	 * @param pattern The pattern for the desired button label.
	 * @param arguments The arguments to be used to format the button label.
	 * @return The button label for the given pattern and arguments.
	 */
	public String
	getButtonLabel(String pattern, Object... arguments) {
		return getString(pattern, buttonLabels, arguments);
	}
	
	/**
	 * Gets an error message for the given key.
	 * @param key The key for the desired error message.
	 * @return The error message for the given key.
	 */
	public String
	getError(String key) {
		return getString(key, errors);
	}
	
	/**
	 * Formats an error message using the specified pattern and arguments.
	 * @param pattern The pattern for the desired error message.
	 * @param arguments The arguments to be used to format the error message.
	 * @return The error message for the given pattern and arguments.
	 */
	public String
	getError(String pattern, Object... arguments) {
		return getString(pattern, errors, arguments);
	}

	/**
	 * Gets a label for the given key.
	 * @param key The key for the desired label.
	 * @return The label for the given key.
	 */
	public String
	getLabel(String key) {
		return getString(key, labels);
	}
	
	/**
	 * Formats a label using the specified pattern and arguments.
	 * @param pattern The pattern for the desired label.
	 * @param arguments The arguments to be used to format the label.
	 * @return The label for the given pattern and arguments.
	 */
	public String
	getLabel(String pattern, Object... arguments) {
		return getString(pattern, labels, arguments);
	}
	
	/**
	 * Gets a log message for the given key.
	 * @param key The key for the desired log message.
	 * @return The log message for the given key.
	 */
	public String
	getLogMessage(String key) {
		return getString(key, logMessages);
	}
	
	/**
	 * Formats a log message using the specified pattern and arguments.
	 * @param pattern The pattern for the desired log message.
	 * @param arguments The arguments to be used to format the log message.
	 * @return The log message for the given pattern and arguments.
	 */
	public String
	getLogMessage(String pattern, Object... arguments) {
		return getString(pattern, logMessages, arguments);
	}
	
	/**
	 * Gets a menu label for the given key.
	 * @param key The key for the desired menu label.
	 * @return The menu label for the given key.
	 */
	public String
	getMenuLabel(String key) {
		return getString(key, menuLabels);
	}
	
	/**
	 * Formats a menu label using the specified pattern and arguments.
	 * @param pattern The pattern for the desired menu label.
	 * @param arguments The arguments to be used to format the menu label.
	 * @return The menu label for the given pattern and arguments.
	 */
	public String
	getMenuLabel(String pattern, Object... arguments) {
		return getString(pattern, menuLabels, arguments);
	}
	
	/**
	 * Gets a message for the given key.
	 * @param key The key for the desired message.
	 * @return The message for the given key.
	 */
	public String
	getMessage(String key) {
		return getString(key, messages);
	}
	
	/**
	 * Formats a message using the specified pattern and arguments.
	 * @param pattern The pattern for the desired message.
	 * @param arguments The arguments to be used to format the message.
	 * @return The message for the given pattern and arguments.
	 */
	public String
	getMessage(String pattern, Object... arguments) {
		return getString(pattern, messages, arguments);
	}
}
