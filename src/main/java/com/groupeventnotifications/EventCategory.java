package com.groupeventnotifications;

enum EventCategory
{
	DROP("GROUP DROP"),
	LEVEL_UP("LEVEL UP"),
	QUEST("QUEST COMPLETED"),
	DIARY("ACHIEVEMENT DIARY"),
	COMBAT_ACHIEVEMENT("COMBAT ACHIEVEMENT"),
	COLLECTION_LOG("COLLECTION LOG");

	private final String title;

	EventCategory(String title)
	{
		this.title = title;
	}

	String getTitle()
	{
		return title;
	}
}
