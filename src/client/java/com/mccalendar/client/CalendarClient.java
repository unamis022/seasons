package com.mccalendar.client;

import java.util.concurrent.ThreadLocalRandom;

import com.mccalendar.GameCalendar;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class CalendarClient implements ClientModInitializer {
	private static final int PARTICLES_PER_TICK = 200;

	@Override
	public void onInitializeClient() {
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("mccalendar", "date"), this::drawDate);
		ClientTickEvents.END_CLIENT_TICK.register(this::blizzard);
	}

	private void drawDate(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) return;
		long day = GameCalendar.dayNumber(client.level.getOverworldClockTime());
		GameCalendar.Date date = GameCalendar.date(day);
		String season = switch (date.season()) {
			case WINTER -> GameCalendar.isBlizzard(day) ? "Winter - Blizzard!" : "Winter";
			case SPRING -> "Spring";
			case SUMMER -> "Summer";
			case AUTUMN -> "Autumn";
		};
		int x = graphics.guiWidth() / 2;
		graphics.centeredText(client.font, date.text(), x, 4, 0xFFFFFFFF);
		graphics.centeredText(client.font, season, x, 15, 0xFFAAE0FF);
	}

	private void blizzard(Minecraft client) {
		if (client.level == null || client.player == null || client.isPaused()) return;
		if (client.level.dimension() != Level.OVERWORLD) return;
		if (!GameCalendar.isBlizzard(GameCalendar.dayNumber(client.level.getOverworldClockTime()))) return;

		ThreadLocalRandom random = ThreadLocalRandom.current();
		for (int i = 0; i < PARTICLES_PER_TICK; i++) {
			double x = client.player.getX() + random.nextDouble(-20, 14);
			double y = client.player.getY() + random.nextDouble(0, 10);
			double z = client.player.getZ() + random.nextDouble(-17, 17);
			BlockPos at = BlockPos.containing(x, y, z);
			// No snow indoors or under cover
			if (client.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at).getY() > at.getY()) continue;
			client.level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z,
					random.nextDouble(0.3, 0.6), -0.1, random.nextDouble(-0.08, 0.08));
		}
	}
}
