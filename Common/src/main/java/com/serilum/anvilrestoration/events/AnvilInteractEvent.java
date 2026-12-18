package com.serilum.anvilrestoration.events;

import com.serilum.anvilrestoration.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class AnvilInteractEvent {
	public static InteractionResult onAnvilClick(Player player, Level level, InteractionHand hand, BlockHitResult blockHitResult) {
		if (level.isClientSide()) {
			return InteractionResult.PASS;
		}

		ItemStack itemStack = player.getItemInHand(hand);
		Item item = itemStack.getItem();
		if (!item.equals(Items.IRON_INGOT) && !item.equals(Items.OBSIDIAN)) {
			return InteractionResult.PASS;
		}

		BlockPos pos = blockHitResult.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (!state.is(BlockTags.ANVIL)) {
			return InteractionResult.PASS;
		}

		BlockState newState;
		if (item.equals(Items.IRON_INGOT)) {
			newState = Util.getRepairedAnvilState(level, state);
		}
		else { // obsidian
			newState = Util.getDamagedAnvilState(level, state);
		}

		if (newState == null) {
			return InteractionResult.PASS;
		}

		level.setBlock(pos, newState, 3);
		
		if (item.equals(Items.IRON_INGOT)) {
			if (!player.isCreative()) {
				itemStack.shrink(1);
			}
			level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ANVIL.placeSound().orElseThrow(), SoundSource.BLOCKS, 0.5F, 1.0F);
		}
		else {
			level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ANVIL.breakSound().orElseThrow(), SoundSource.BLOCKS, 0.5F, 1.0F);
		}

		return InteractionResult.SUCCESS;
	}
}
