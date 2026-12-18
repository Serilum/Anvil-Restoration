package com.serilum.anvilrestoration.util;

import com.serilum.collective.functions.BlockFunctions;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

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
		Identifier newAnvilId = Identifier.tryParse(anvilId.substring(0, anvilId.length() - currentStage.length()) + newStage);

		Registry<Block> blockRegistry = level.registryAccess().lookupOrThrow(Registries.BLOCK);
		if (newAnvilId == null || !blockRegistry.containsKey(newAnvilId)) {
			return null;
		}

		Optional<Holder.Reference<Block>> optionalNewAnvil = blockRegistry.get(newAnvilId);
		if (optionalNewAnvil.isEmpty()) {
			return null;
		}

		BlockState newAnvilState = optionalNewAnvil.get().value().withPropertiesOf(anvilState);
		if (!newAnvilState.is(BlockTags.ANVIL)) {
			return null;
		}

		return newAnvilState;
	}
}
