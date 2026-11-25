package wandcraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import wandcraft.client.spellpot_renders.SpellPotRenderer;
import wandcraft.mod_registerers.ModBlockEntities;
import wandcraft.mod_registerers.ModBlocks;
import wandcraft.blocks.SpellPot;

import java.util.List;

public class WandcraftClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HudRenderer.initialize();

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

		BlockEntityRenderers.register(ModBlockEntities.SPELL_POT_ENTITY, SpellPotRenderer::new);
	}
}