package com.groupeventnotifications;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(GroupEventNotificationsConfig.GROUP)
public interface GroupEventNotificationsConfig extends Config
{
	String GROUP = "groupEventNotifications";

	@ConfigItem(keyName = "minimumDropValue", name = "Minimum drop value",
		description = "Only show drops worth at least this much. Unpriced always-list items are still shown.", position = 0)
	@Units("gp")
	@Range(min = 0)
	default int minimumDropValue() { return 1_000_000; }

	@ConfigItem(keyName = "alwaysNotifyItems", name = "Always notify items",
		description = "Comma-separated item names, matched without regard to capitalisation", position = 1)
	default String alwaysNotifyItems() { return ""; }

	@ConfigItem(keyName = "ignoredItems", name = "Ignored items",
		description = "Comma-separated item names that never create a drop notification", position = 2)
	default String ignoredItems() { return ""; }

	@ConfigItem(keyName = "showDrops", name = "Drops", description = "Show drop notifications", position = 3)
	default boolean showDrops() { return true; }

	@ConfigItem(keyName = "showLevelUps", name = "Level ups", description = "Show level-up notifications", position = 4)
	default boolean showLevelUps() { return true; }

	@ConfigItem(keyName = "showQuests", name = "Quests", description = "Show quest notifications", position = 5)
	default boolean showQuests() { return true; }

	@ConfigItem(keyName = "showDiaries", name = "Achievement diaries", description = "Show diary notifications", position = 6)
	default boolean showDiaries() { return true; }

	@ConfigItem(keyName = "showCombatAchievements", name = "Combat achievements",
		description = "Show combat achievement notifications", position = 7)
	default boolean showCombatAchievements() { return true; }

	@ConfigItem(keyName = "showCollectionLog", name = "Collection log",
		description = "Show collection log notifications", position = 8)
	default boolean showCollectionLog() { return true; }

	@ConfigItem(keyName = "durationSeconds", name = "Duration",
		description = "How long each notification remains visible", position = 9)
	@Units(Units.SECONDS)
	@Range(min = 2, max = 20)
	default int durationSeconds() { return 6; }

	@ConfigItem(keyName = "playSound", name = "Sound", description = "Play a short system sound", position = 10)
	default boolean playSound() { return true; }

	@ConfigItem(keyName = "debugMode", name = "Debug mode",
		description = "Log chat message type, sender and plain text locally to RuneLite logs", position = 11)
	default boolean debugMode() { return false; }

}
