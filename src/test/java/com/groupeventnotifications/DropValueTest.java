package com.groupeventnotifications;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DropValueTest
{
	@Test
	public void coinsAlwaysUseTheirStackSizeAsValue()
	{
		assertEquals(1_433, GroupEventNotificationsPlugin.calculateDropValue("coins", 0, 1_433));
	}

	@Test
	public void regularItemsUseMarketPriceTimesQuantity()
	{
		assertEquals(3_540, GroupEventNotificationsPlugin.calculateDropValue("cosmic rune", 118, 30));
	}
}
