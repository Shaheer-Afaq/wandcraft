package wandcraft.client.spellpot_renderers;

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
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import wandcraft.Wandcraft;
import wandcraft.blocks.PotStage;
import wandcraft.blocks.SpellPotEntity;
import wandcraft.mod_registerers.ModItems;

import java.util.List;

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
    public void extractRenderState(SpellPotEntity pot, SpellPotRenderState state, float partialTicks, @NonNull Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(pot, state, partialTicks, cameraPosition, breakProgress);

        Level level = pot.getLevel();

        state.brewProgress = pot.getBrewProgress();
        state.time =  pot.getAnimTime(partialTicks);

        boolean ready = pot.stage() == PotStage.READY;

        ItemStack[] stacks = {
                new ItemStack(ModItems.spellPartFor(pot.getSpell())),
                new ItemStack(ModItems.spellTypePartFor(pot.getSpellType())),
                new ItemStack(ModItems.spellModPartFor(pot.getSpellMod()))
        };

        for (int i = 0; i < 3; i++){
            itemModelResolver.updateForTopItem(state.parts[i], ready ? ItemStack.EMPTY : stacks[i], ItemDisplayContext.FIXED, level, null, i);
        }

        ItemStack bottle = ItemStack.EMPTY;
        if (ready) {
            bottle = new ItemStack(Items.STICK);
            bottle.set(DataComponents.ITEM_MODEL, Wandcraft.id("spell"));
            bottle.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(pot.getSpell().color())));
        }
        itemModelResolver.updateForTopItem(state.spell_bottle, bottle, ItemDisplayContext.FIXED, level, null, 0);
    }

    @Override
    public void submit(SpellPotRenderState state, @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState camera) {
        ItemStackRenderState[] renderStates = state.parts;
        for (int i = 0;  i < renderStates.length; i++){
            if (renderStates[i].isEmpty()) continue;
            double angle = state.time * 0.08 + i * (2*Math.PI/ renderStates.length);

            poseStack.pushPose();

            poseStack.translate(
                    0.5 + (1 - (state.brewProgress * state.brewProgress))  * Math.cos(angle) * 0.5,
                    1.3 + (1 - (state.brewProgress * state.brewProgress)) * Math.sin(state.time * 0.4 + i) * 0.2,
                    0.5 + (1 - (state.brewProgress * state.brewProgress)) * Math.sin(angle) * 0.5
            );
            poseStack.rotate(Axis.YP, (float) (angle + Math.PI/2));
            poseStack.rotate(Axis.ZP, (float) Math.sin(state.time * 0.1f + i) * 0.4f);
            float scale = (1 - state.brewProgress + 0.4f) * 0.5f;
            poseStack.scale(scale, scale, scale);

            state.parts[i].submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

            poseStack.popPose();
        }

        if (!state.spell_bottle.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 1.5 + Math.sin(state.time * 0.05) * 0.1, 0.5);
            poseStack.rotate(Axis.ZP, (float) Math.sin(state.time * 0.03f) * 0.1f);
            poseStack.rotate(Axis.XP, (float) Math.sin(state.time * 0.05f) * 0.1f);
            poseStack.rotate(Axis.YP, state.time * 0.006f);
            poseStack.scale(1f, 1f, 1f);
            state.spell_bottle.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }
}
