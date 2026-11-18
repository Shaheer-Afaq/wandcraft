package wandcraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorResolverRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import wandcraft.blocks.ModBlocks;
import wandcraft.blocks.Spell;
import wandcraft.blocks.SpellPot;

import java.util.List;

public class WandcraftClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockColorRegistry.register(List.of(new BlockTintSource() {
			@Override
			public int color(BlockState state) {
				return ARGB.opaque(state.getValue(SpellPot.SPELL).color());
			}

			@Override
			public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
				return ARGB.opaque(state.getValue(SpellPot.SPELL).color());
			}
		}), ModBlocks.SPELL_POT);

		ColorResolverRegistry.register();
	}
}