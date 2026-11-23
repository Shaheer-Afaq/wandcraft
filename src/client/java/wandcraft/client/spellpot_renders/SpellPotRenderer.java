package wandcraft.client.spellpot_renders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import wandcraft.blocks.PotStage;
import wandcraft.blocks.SpellPotEntity;
import wandcraft.mod_registerers.ModItems;

public class SpellPotRenderer implements BlockEntityRenderer<SpellPotEntity, SpellPotRenderState> {

    private final ItemModelResolver itemModelResolver;

    public SpellPotRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public SpellPotRenderState createRenderState() {
        return new SpellPotRenderState();
    }

    @Override
    public void extractRenderState(SpellPotEntity pot, SpellPotRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(pot, state, partialTicks, cameraPosition, breakProgress);

        Level level = pot.getLevel();

        state.brewProgress = pot.getBrewProgress();
        state.time =  pot.getAnimTime(partialTicks);

        System.out.println(state.brewProgress);

        boolean hide = pot.stage() == PotStage.READY;

        ItemStack[] stacks = {
                new ItemStack(ModItems.spellPartFor(pot.getSpell())),
                new ItemStack(ModItems.spellTypePartFor(pot.getSpellType())),
                new ItemStack(ModItems.spellModPartFor(pot.getSpellMod()))
        };

        for (int i = 0; i < 3; i++){
            itemModelResolver.updateForTopItem(state.itemStackRenderStates[i], hide ? ItemStack.EMPTY : stacks[i], ItemDisplayContext.FIXED, level, null, i);
        }
    }

    @Override
    public void submit(SpellPotRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        ItemStackRenderState[] renderStates = state.itemStackRenderStates;
        for (int i = 0;  i < renderStates.length; i++){
            if (renderStates[i].isEmpty()) continue;
            double angle = state.time * 0.08 + i * (2*Math.PI/ renderStates.length);

            poseStack.pushPose();

            poseStack.translate(
                    0.5 + (1 - state.brewProgress) * Math.cos(angle) * 0.5,
                    1.3 + (1 - state.brewProgress) * Math.sin(state.time * 0.4 + i) * 0.2,
                    0.5 + (1 - state.brewProgress) * Math.sin(angle) * 0.5
            );
            poseStack.rotate(Axis.YP, (float) (angle + Math.PI/2));
            poseStack.rotate(Axis.ZP, (float) Math.sin(state.time*0.1f + i) * 0.4f);
            poseStack.scale(0.4f, 0.4f, 0.4f);

            state.itemStackRenderStates[i].submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

            poseStack.popPose();
        }
    }
}
