package com.groupeventnotifications;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.Instant;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;
import net.runelite.client.ui.overlay.components.TextComponent;

final class GroupEventNotificationsOverlay extends Overlay
{
	private static final int WIDTH = 380;
	private static final int HEIGHT = 100;
	private final GroupEventNotificationsPlugin plugin;

	@Inject
	GroupEventNotificationsOverlay(GroupEventNotificationsPlugin plugin)
	{
		this.plugin = plugin;
		setPosition(OverlayPosition.TOP_CENTER);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		GroupEvent event = plugin.peekEvent();
		if (event == null || event.getExpiresAt().isBefore(Instant.now()))
		{
			plugin.removeExpiredEvent();
			return null;
		}

		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Color accent = accent(event.getCategory());
		graphics.setColor(new Color(18, 18, 22, 230));
		graphics.fillRoundRect(0, 0, WIDTH, HEIGHT, 16, 16);
		graphics.setColor(accent);
		graphics.fillRoundRect(0, 0, 7, HEIGHT, 16, 16);
		graphics.drawRoundRect(0, 0, WIDTH - 1, HEIGHT - 1, 16, 16);

		int textX = 22;
		if (event.getImage() != null)
		{
			graphics.drawImage(event.getImage(), 20, 35, null);
			textX = 70;
		}
		drawText(graphics, event.getCategory().getTitle(), textX, 24, accent, Font.BOLD, 14);
		drawText(graphics, event.getPlayer(), textX, 48, Color.WHITE, Font.BOLD, 16);
		drawText(graphics, shorten(event.getDetail(), 39), textX, 70, new Color(235, 235, 235), Font.PLAIN, 14);
		if (event.getValue() > 0)
		{
			drawText(graphics, String.format("%,d gp", event.getValue()), textX, 90,
				new Color(255, 207, 64), Font.BOLD, 13);
		}
		return new Dimension(WIDTH, HEIGHT);
	}

	private void drawText(Graphics2D graphics, String text, int x, int y, Color color, int style, int size)
	{
		TextComponent component = new TextComponent();
		component.setPosition(new java.awt.Point(x, y));
		component.setText(text);
		component.setColor(color);
		component.setFont(graphics.getFont().deriveFont(style, size));
		component.render(graphics);
	}

	private Color accent(EventCategory category)
	{
		switch (category)
		{
			case DROP: return new Color(178, 102, 255);
			case LEVEL_UP: return new Color(38, 198, 218);
			case QUEST: return new Color(83, 214, 120);
			case DIARY: return new Color(255, 193, 7);
			case COMBAT_ACHIEVEMENT: return new Color(239, 83, 80);
			default: return new Color(66, 165, 245);
		}
	}

	private String shorten(String value, int maximum)
	{
		return value.length() <= maximum ? value : value.substring(0, maximum - 1) + "…";
	}
}
