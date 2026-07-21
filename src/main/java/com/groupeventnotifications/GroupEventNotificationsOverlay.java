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
	private static final int MIN_WIDTH = 210;
	private static final int MAX_WIDTH = 300;
	private static final int HEIGHT = 92;
	private static final int PADDING = 14;
	private static final int ICON_SIZE = 36;
	private static final int ICON_GAP = 8;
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

		String title = event.getCategory().getTitle();
		String player = event.getPlayer();
		String detail = shorten(event.getDetail(), 34);
		String value = event.getValue() > 0 ? String.format("%,d gp", event.getValue()) : "";
		Font titleFont = graphics.getFont().deriveFont(Font.BOLD, 11f);
		Font playerFont = graphics.getFont().deriveFont(Font.BOLD, 13f);
		Font detailFont = graphics.getFont().deriveFont(Font.PLAIN, 12f);
		Font valueFont = graphics.getFont().deriveFont(Font.BOLD, 11f);
		int textWidth = Math.max(
			Math.max(textWidth(graphics, title, titleFont), textWidth(graphics, player, playerFont)),
			Math.max(textWidth(graphics, detail, detailFont), textWidth(graphics, value, valueFont)));
		int iconArea = event.getImage() == null ? 0 : ICON_SIZE + ICON_GAP;
		int width = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, textWidth + iconArea + PADDING * 2));
		int groupWidth = textWidth + iconArea;
		int groupX = (width - groupWidth) / 2;
		int textCenterX = groupX + iconArea + textWidth / 2;

		AffineTransform originalTransform = graphics.getTransform();
		graphics.translate(0, slideOffset);
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Color accent = accent(event.getCategory());
		drawOsrsFrame(graphics, width, HEIGHT, accent);

		if (event.getImage() != null)
		{
			graphics.drawImage(event.getImage(), groupX, (HEIGHT - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE, null);
		}
		drawCenteredText(graphics, title, textCenterX, 22, accent, titleFont);
		drawCenteredText(graphics, player, textCenterX, 42, Color.WHITE, playerFont);
		drawCenteredText(graphics, detail, textCenterX, 61, new Color(224, 219, 207), detailFont);
		if (event.getValue() > 0)
		{
			drawCenteredText(graphics, value, textCenterX, 80, new Color(255, 205, 54), valueFont);
		}
		graphics.setTransform(originalTransform);
		return new Dimension(width, HEIGHT);
	}

	private void drawOsrsFrame(Graphics2D graphics, int width, int height, Color accent)
	{
		graphics.setColor(new Color(8, 8, 8, 245));
		graphics.fillRect(0, 0, width, height);
		graphics.setColor(new Color(71, 69, 63));
		graphics.drawRect(1, 1, width - 3, height - 3);
		graphics.setColor(new Color(30, 30, 30, 245));
		graphics.fillRect(5, 5, width - 10, height - 10);
		graphics.setColor(new Color(62, 61, 57));
		graphics.drawLine(5, 5, width - 6, 5);
		graphics.drawLine(5, 5, 5, height - 6);
		graphics.setColor(new Color(12, 12, 12));
		graphics.drawLine(5, height - 6, width - 6, height - 6);
		graphics.drawLine(width - 6, 5, width - 6, height - 6);
		graphics.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 170));
		graphics.fillRect(7, 7, width - 14, 2);
	}

	private double clamp(double value)
	{
		return Math.max(0.0, Math.min(1.0, value));
	}

	private double easeOutCubic(double value)
	{
		return 1.0 - Math.pow(1.0 - value, 3.0);
	}

	private int textWidth(Graphics2D graphics, String text, Font font)
	{
		return text.isEmpty() ? 0 : graphics.getFontMetrics(font).stringWidth(text);
	}

	private void drawCenteredText(Graphics2D graphics, String text, int centerX, int y, Color color, Font font)
	{
		TextComponent component = new TextComponent();
		component.setPosition(new java.awt.Point(centerX - textWidth(graphics, text, font) / 2, y));
		component.setText(text);
		component.setColor(color);
		component.setFont(font);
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
		return value.length() <= maximum ? value : value.substring(0, maximum - 3) + "...";
	}
}
