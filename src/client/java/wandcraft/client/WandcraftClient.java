package wandcraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import wandcraft.client.spell_renderers.DomeParticles;
import wandcraft.client.spellpot_renderers.SpellPotRenderer;
import wandcraft.mod_registerers.ModBlockEntities;
import wandcraft.mod_registerers.ModBlocks;
import wandcraft.blocks.SpellPot;
import wandcraft.mod_registerers.ModEntities;

import java.util.List;

public class WandcraftClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		WandHudRenderer.initialize();
		DomeParticles.initialize();

		BlockColorRegistry.register(List.of(new BlockTintSource() {
			@Override
			public int color(@NonNull BlockState state) {
				return ARGB.opaque(state.getValue(SpellPot.SPELL).color());
			}

			@Override
			public int colorInWorld(@NonNull BlockState state, @NonNull BlockAndTintGetter level, @NonNull BlockPos pos) {
				return ARGB.opaque(state.getValue(SpellPot.SPELL).color());
			}
		}), ModBlocks.SPELL_POT);

		BlockEntityRenderers.register(ModBlockEntities.SPELL_POT_ENTITY, SpellPotRenderer::new);

		EntityRenderers.register(ModEntities.SPELL_PROJECTILE, context -> new ThrownItemRenderer<>(context, 2, true));
		EntityRenderers.register(ModEntities.INVISIBLE_PROJECTILE, NoopRenderer::new);
	}
}