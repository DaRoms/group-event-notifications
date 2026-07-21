package com.groupeventnotifications;

import java.awt.image.BufferedImage;
import java.time.Instant;

final class GroupEvent
{
	private final EventCategory category;
	private final String player;
	private final String detail;
	private final String source;
	private final int itemId;
	private final int quantity;
	private final int value;
	private Instant startsAt;
	private Instant expiresAt;
	private BufferedImage image;

	GroupEvent(EventCategory category, String player, String detail, String source, int itemId,
		int quantity, int value, Instant expiresAt)
	{
		this.category = category;
		this.player = player;
		this.detail = detail;
		this.source = source;
		this.itemId = itemId;
		this.quantity = quantity;
		this.value = value;
		this.startsAt = Instant.now();
		this.expiresAt = expiresAt;
	}

	EventCategory getCategory() { return category; }
	String getPlayer() { return player; }
	String getDetail() { return detail; }
	String getSource() { return source; }
	int getItemId() { return itemId; }
	int getQuantity() { return quantity; }
	int getValue() { return value; }
	Instant getStartsAt() { return startsAt; }
	void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
	Instant getExpiresAt() { return expiresAt; }
	void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
	BufferedImage getImage() { return image; }
	void setImage(BufferedImage image) { this.image = image; }
}
