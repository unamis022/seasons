package com.mccalendar;

import java.util.concurrent.ThreadLocalRandom;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

public class CalendarMod implements ModInitializer {
	// Blizzard strength settings
	private static final int TICKS_BETWEEN_SNOWFALL = 5;
	private static final int FLAKES_PER_PLAYER = 16; // snow layers added each time
	private static final int RADIUS = 48;            // blocks around each player

	public static Block SNOWDRIFT;
	private int ticks;

	@Override
	public void onInitialize() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK,
				Identifier.fromNamespaceAndPath("mccalendar", "snowdrift"));
		SNOWDRIFT = Registry.register(BuiltInRegistries.BLOCK, key, new SnowdriftBlock(
				BlockBehaviour.Properties.of()
						.mapColor(MapColor.SNOW)
						.replaceable()
						.noOcclusion()
						.strength(0.1F)
						.sound(SoundType.SNOW)
						.setId(key)));

		ServerTickEvents.END_LEVEL_TICK.register(this::tick);
	}

	private void tick(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) return;
		if (++ticks % TICKS_BETWEEN_SNOWFALL != 0) return;
		if (!GameCalendar.isBlizzard(GameCalendar.dayNumber(level.getOverworldClockTime()))) return;

		ThreadLocalRandom random = ThreadLocalRandom.current();
		for (ServerPlayer player : level.players()) {
			for (int i = 0; i < FLAKES_PER_PLAYER; i++) {
				BlockPos column = player.blockPosition().offset(
						random.nextInt(-RADIUS, RADIUS + 1), 0, random.nextInt(-RADIUS, RADIUS + 1));
				if (level.hasChunkAt(column)) addSnow(level, column);
			}
		}
	}

	private void addSnow(ServerLevel level, BlockPos column) {
		BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
		if (level.getBlockState(pos.below()).is(SNOWDRIFT)) pos = pos.below();
		// Climb past full drifts
		while (isFull(level.getBlockState(pos))) pos = pos.above();
		// Never deeper than 2 blocks
		if (isFull(level.getBlockState(pos.below())) && isFull(level.getBlockState(pos.below(2)))) return;

		BlockState state = level.getBlockState(pos);
		if (state.is(SNOWDRIFT)) {
			int layers = state.getValue(SnowLayerBlock.LAYERS);
			level.setBlockAndUpdate(pos, state.setValue(SnowLayerBlock.LAYERS, layers + 1));
		} else if (state.isAir() || state.is(Blocks.SHORT_GRASS)) {
			BlockPos below = pos.below();
			BlockState ground = level.getBlockState(below);
			if (isFull(ground) || ground.isFaceSturdy(level, below, Direction.UP)) {
				level.setBlockAndUpdate(pos, SNOWDRIFT.defaultBlockState());
			}
		}
	}

	private static boolean isFull(BlockState state) {
		return state.is(SNOWDRIFT) && state.getValue(SnowLayerBlock.LAYERS) == 8;
	}
}
