package com.groupeventnotifications;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.time.Duration;
import java.time.Instant;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;
import net.runelite.client.ui.overlay.components.TextComponent;

final class GroupEventNotificationsOverlay extends Overlay
{
	private static final int WIDTH = 300;
	private static final int HEIGHT = 76;
	private static final long ANIMATION_MILLIS = 350;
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
		Instant now = Instant.now();
		if (event == null || event.getExpiresAt().isBefore(now))
		{
			plugin.removeExpiredEvent();
			return null;
		}
		if (event.getStartsAt().isAfter(now))
		{
			return null;
		}

		long elapsed = Duration.between(event.getStartsAt(), now).toMillis();
		long remaining = Duration.between(now, event.getExpiresAt()).toMillis();
		double enterProgress = clamp(elapsed / (double) ANIMATION_MILLIS);
		double exitProgress = clamp(remaining / (double) ANIMATION_MILLIS);
		double visibility = Math.min(easeOutCubic(enterProgress), easeOutCubic(exitProgress));
		int slideOffset = (int) Math.round(-HEIGHT * (1.0 - visibility));
		AffineTransform originalTransform = graphics.getTransform();
		graphics.translate(0, slideOffset);

		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Color accent = accent(event.getCategory());
		graphics.setColor(new Color(18, 18, 22, 230));
		graphics.fillRoundRect(0, 0, WIDTH, HEIGHT, 16, 16);
		graphics.setColor(accent);
		graphics.fillRoundRect(0, 0, 7, HEIGHT, 16, 16);
		graphics.drawRoundRect(0, 0, WIDTH - 1, HEIGHT - 1, 16, 16);

		int textX = 18;
		if (event.getImage() != null)
		{
			graphics.drawImage(event.getImage(), 15, 31, 32, 32, null);
			textX = 55;
		}
		drawText(graphics, event.getCategory().getTitle(), textX, 18, accent, Font.BOLD, 11);
		drawText(graphics, event.getPlayer(), textX, 37, Color.WHITE, Font.BOLD, 13);
		drawText(graphics, shorten(event.getDetail(), 34), textX, 54, new Color(235, 235, 235), Font.PLAIN, 12);
		if (event.getValue() > 0)
		{
			drawText(graphics, String.format("%,d gp", event.getValue()), textX, 70,
				new Color(255, 207, 64), Font.BOLD, 11);
		}
		graphics.setTransform(originalTransform);
		return new Dimension(WIDTH, HEIGHT);
	}

	private double clamp(double value)
	{
		return Math.max(0.0, Math.min(1.0, value));
	}

	private double easeOutCubic(double value)
	{
		return 1.0 - Math.pow(1.0 - value, 3.0);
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
