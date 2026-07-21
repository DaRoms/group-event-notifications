package com.groupeventnotifications;

final class ParsedGroupEvent
{
	private final EventCategory category;
	private final String player;
	private final String detail;
	private final String itemName;
	private final int quantity;

	ParsedGroupEvent(EventCategory category, String player, String detail, String itemName, int quantity)
	{
		this.category = category;
		this.player = player;
		this.detail = detail;
		this.itemName = itemName;
		this.quantity = quantity;
	}

	EventCategory getCategory() { return category; }
	String getPlayer() { return player; }
	String getDetail() { return detail; }
	String getItemName() { return itemName; }
	int getQuantity() { return quantity; }
}
