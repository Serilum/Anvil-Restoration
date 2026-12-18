package com.serilum.anvilrestoration.util;

import com.natamus.collective.functions.BlockFunctions;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class Util {
	public static BlockState getRepairedAnvilState(Level level, BlockState anvilState) {
		String anvilId = BlockFunctions.getBlockId(level, anvilState.getBlock());
		if (anvilId.endsWith("damaged_anvil")) {
			return getAnvilStateWithStage(level, anvilState, "damaged_anvil", "chipped_anvil");
		}
		if (anvilId.endsWith("chipped_anvil")) {
			return getAnvilStateWithStage(level, anvilState, "chipped_anvil", "anvil");
		}

		return null;
	}

	public static BlockState getDamagedAnvilState(Level level, BlockState anvilState) {
		String anvilId = BlockFunctions.getBlockId(level, anvilState.getBlock());
		if (anvilId.endsWith("damaged_anvil")) {
			return null;
		}
		if (anvilId.endsWith("chipped_anvil")) {
			return getAnvilStateWithStage(level, anvilState, "chipped_anvil", "damaged_anvil");
		}
		if (anvilId.endsWith("anvil")) {
			return getAnvilStateWithStage(level, anvilState, "anvil", "chipped_anvil");
		}

		return null;
	}

	public static BlockState getAnvilStateWithStage(Level level, BlockState anvilState, String currentStage, String newStage) {
		String anvilId = BlockFunctions.getBlockId(level, anvilState.getBlock());
		ResourceLocation newAnvilId = ResourceLocation.tryParse(anvilId.substring(0, anvilId.length() - currentStage.length()) + newStage);

		Registry<Block> blockRegistry = level.registryAccess().registryOrThrow(Registries.BLOCK);
		if (newAnvilId == null || !blockRegistry.containsKey(newAnvilId)) {
			return null;
		}

		BlockState newAnvilState = blockRegistry.get(newAnvilId).withPropertiesOf(anvilState);
		if (!newAnvilState.is(BlockTags.ANVIL)) {
			return null;
		}

		return newAnvilState;
	}
}
