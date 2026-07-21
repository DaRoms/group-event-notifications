package com.groupeventnotifications;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * All message-format assumptions live here. Add real messages captured by debug
 * mode as test cases before widening a pattern.
 */
final class GroupEventParser
{
	private static final String PLAYER = "(?<player>[^:]+?)";
	private static final Pattern DROP = Pattern.compile("^" + PLAYER
		+ "(?: has)? (?:received|obtained|got) (?:(?<quantity>[0-9,]+) x )?(?<item>.+?)(?: from (?<source>.+?))?[.!]?$",
		Pattern.CASE_INSENSITIVE);
	private static final Pattern GIM_DROP = Pattern.compile("^" + PLAYER
		+ " received a drop: (?:(?<quantity>[0-9,]+) x )?(?<item>.+?)"
		+ "(?: \\([0-9,]+ coins?\\))?(?: from (?<source>.+?))?[.!]?$", Pattern.CASE_INSENSITIVE);
	private static final Pattern LEVEL_UP = Pattern.compile("^" + PLAYER
		+ "(?: has)? (?:reached|achieved) (?:level )?(?<level>[0-9]{1,4}) (?:in|for) (?<skill>[A-Za-z ]+?)[.!]?$",
		Pattern.CASE_INSENSITIVE);
	private static final Pattern LEVEL_UP_REVERSED = Pattern.compile("^" + PLAYER
		+ "(?: has)? (?:reached|achieved) (?<skill>[A-Za-z ]+?) level (?<level>[0-9]{1,4})[.!]?$",
		Pattern.CASE_INSENSITIVE);
	private static final Pattern QUEST = Pattern.compile("^" + PLAYER
		+ "(?: has)? completed (?:the quest )?(?<detail>.+?)[.!]?$", Pattern.CASE_INSENSITIVE);
	private static final Pattern DIARY = Pattern.compile("^" + PLAYER
		+ "(?: has)? completed (?:(?:an?|the) )?(?:achievement diary|diary)(?:: | - )?(?<detail>.+?)[.!]?$",
		Pattern.CASE_INSENSITIVE);
	private static final Pattern COMBAT = Pattern.compile("^" + PLAYER
		+ "(?: has)? completed (?:(?:the|a) )?combat achievement(?:: | - )?(?<detail>.+?)[.!]?$",
		Pattern.CASE_INSENSITIVE);
	private static final Pattern COLLECTION = Pattern.compile("^" + PLAYER
		+ "(?: has)? added (?<detail>.+?) to (?:their|the) collection log[.!]?$", Pattern.CASE_INSENSITIVE);

	Optional<ParsedGroupEvent> parse(String message)
	{
		Matcher matcher = COMBAT.matcher(message);
		if (matcher.matches()) return achievement(matcher, EventCategory.COMBAT_ACHIEVEMENT);
		matcher = DIARY.matcher(message);
		if (matcher.matches()) return achievement(matcher, EventCategory.DIARY);
		matcher = QUEST.matcher(message);
		if (matcher.matches()) return achievement(matcher, EventCategory.QUEST);
		matcher = COLLECTION.matcher(message);
		if (matcher.matches()) return achievement(matcher, EventCategory.COLLECTION_LOG);
		matcher = LEVEL_UP.matcher(message);
		if (matcher.matches()) return levelUp(matcher);
		matcher = LEVEL_UP_REVERSED.matcher(message);
		if (matcher.matches()) return levelUp(matcher);
		matcher = GIM_DROP.matcher(message);
		if (matcher.matches()) return drop(matcher);
		matcher = DROP.matcher(message);
		if (!matcher.matches()) return Optional.empty();
		return drop(matcher);
	}

	private Optional<ParsedGroupEvent> drop(Matcher matcher)
	{
		String quantity = matcher.group("quantity");
		int amount = quantity == null ? 1 : parseQuantity(quantity);
		String item = clean(matcher.group("item"));
		String source = clean(matcher.group("source"));
		String detail = amount > 1 ? String.format("%,d x %s", amount, item) : item;
		return Optional.of(new ParsedGroupEvent(EventCategory.DROP,
			clean(matcher.group("player")), detail, item, source, amount));
	}

	private Optional<ParsedGroupEvent> levelUp(Matcher matcher)
	{
		String detail = clean(matcher.group("skill")) + " level " + matcher.group("level");
		return Optional.of(new ParsedGroupEvent(EventCategory.LEVEL_UP,
			clean(matcher.group("player")), detail, null, "", 1));
	}

	private Optional<ParsedGroupEvent> achievement(Matcher matcher, EventCategory category)
	{
		return Optional.of(new ParsedGroupEvent(category, clean(matcher.group("player")),
			clean(matcher.group("detail")), null, "", 1));
	}

	private int parseQuantity(String value)
	{
		try { return Math.max(1, Integer.parseInt(value.replace(",", ""))); }
		catch (NumberFormatException ignored) { return 1; }
	}

	private String clean(String value)
	{
		return value == null ? "" : value.trim().replaceAll("[.!]+$", "");
	}
}
