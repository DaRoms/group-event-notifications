package com.groupeventnotifications;

import com.google.inject.Provides;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.ItemID;
import net.runelite.api.SoundEffectID;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.http.api.item.ItemPrice;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(name = "GIM Notifications", description = "Prominent Group Ironman event notifications", tags = {"group", "ironman", "gim", "drop"})
public class GroupEventNotificationsPlugin extends Plugin
{
	private static final int MAX_QUEUE_SIZE = 10;
	private final Deque<GroupEvent> events = new ArrayDeque<>();
	private final GroupEventParser parser = new GroupEventParser();

	@Inject private GroupEventNotificationsConfig config;
	@Inject private Client client;
	@Inject private GroupEventNotificationsOverlay overlay;
	@Inject private OverlayManager overlayManager;
	@Inject private ItemManager itemManager;

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		events.clear();
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.CLAN_GIM_MESSAGE)
		{
			return;
		}

		String message = Text.removeTags(event.getMessage()).trim();
		if (config.debugMode())
		{
			log.info("GEN chat: type={}, name='{}', message='{}'", event.getType(),
				Text.removeTags(event.getName()), message);
		}

		parser.parse(message).filter(this::categoryEnabled).ifPresent(this::handle);
	}

	private void handle(ParsedGroupEvent parsed)
	{
		if (parsed.getCategory() != EventCategory.DROP)
		{
			enqueue(new GroupEvent(parsed.getCategory(), parsed.getPlayer(), parsed.getDetail(), parsed.getSource(),
				-1, 1, 0, expiry()));
			return;
		}

		String normalizedName = normalize(parsed.getItemName());
		if (csv(config.ignoredItems()).contains(normalizedName)) return;
		boolean always = csv(config.alwaysNotifyItems()).contains(normalizedName);
		Optional<ItemPrice> match = itemManager.search(parsed.getItemName()).stream()
			.filter(item -> normalize(item.getName()).equals(normalizedName)).findFirst();
		int itemId = "coins".equals(normalizedName) ? ItemID.COINS_995 : match.map(ItemPrice::getId).orElse(-1);
		int marketPrice = match.map(ItemPrice::getPrice).orElse(0);
		int value = calculateDropValue(normalizedName, marketPrice, parsed.getQuantity());
		if (!always && value < config.minimumDropValue()) return;

		GroupEvent notification = new GroupEvent(EventCategory.DROP, parsed.getPlayer(), parsed.getDetail(), parsed.getSource(),
			itemId, parsed.getQuantity(), value, expiry());
		if (itemId >= 0) notification.setImage(itemManager.getImage(itemId, parsed.getQuantity(), false));
		enqueue(notification);
	}

	private void enqueue(GroupEvent event)
	{
		removeExpiredEvent();
		while (events.size() >= MAX_QUEUE_SIZE) events.removeLast();
		Instant now = Instant.now();
		Instant displayAfter = events.isEmpty() || events.peekLast().getExpiresAt().isBefore(now)
			? now : events.peekLast().getExpiresAt();
		event.setStartsAt(displayAfter);
		event.setExpiresAt(displayAfter.plusSeconds(config.durationSeconds()));
		events.addLast(event);
		if (config.playSound())
		{
			client.playSoundEffect(SoundEffectID.GE_ADD_OFFER_DINGALING);
		}
	}

	GroupEvent peekEvent() { return events.peekFirst(); }
	void removeExpiredEvent()
	{
		while (!events.isEmpty() && events.peekFirst().getExpiresAt().isBefore(Instant.now())) events.removeFirst();
	}

	private Instant expiry() { return Instant.now().plusSeconds(config.durationSeconds()); }
	static int calculateDropValue(String normalizedName, int marketPrice, int quantity)
	{
		int unitPrice = "coins".equals(normalizedName) ? 1 : Math.max(0, marketPrice);
		return (int) Math.min(Integer.MAX_VALUE, (long) unitPrice * Math.max(1, quantity));
	}

	private boolean categoryEnabled(ParsedGroupEvent event)
	{
		switch (event.getCategory())
		{
			case DROP: return config.showDrops();
			case LEVEL_UP: return config.showLevelUps();
			case QUEST: return config.showQuests();
			case DIARY: return config.showDiaries();
			case COMBAT_ACHIEVEMENT: return config.showCombatAchievements();
			case COLLECTION_LOG: return config.showCollectionLog();
			default: return false;
		}
	}

	private Set<String> csv(String value)
	{
		return Arrays.stream(value.split(",")).map(this::normalize).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
	}
	private String normalize(String value) { return value.trim().toLowerCase(Locale.ENGLISH); }

	@Provides
	GroupEventNotificationsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(GroupEventNotificationsConfig.class);
	}
}
