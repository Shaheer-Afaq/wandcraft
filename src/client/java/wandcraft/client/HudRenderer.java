package wandcraft.client;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import wandcraft.Wandcraft;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.mod_registerers.ModComponents;
import wandcraft.wand.StoredSpell;
import wandcraft.wand.Wand;
import wandcraft.wand.WandSpells;

public class HudRenderer {

    public static void initialize() {
        HudElementRegistry.replaceElement(VanillaHudElements.INFO_BAR, original -> (graphics, delta) -> {
            Player player = Minecraft.getInstance().player;
            if (player == null || !(player.getMainHandItem().getItem() instanceof Wand)) {
                original.extractRenderState(graphics, delta);
                return;
            }
            drawEnergyBar(graphics, player);
        });
    }

    private static void drawEnergyBar(GuiGraphicsExtractor graphics, Player player){
        int w = 182, h = 5;
        int x = graphics.guiWidth() / 2 - w / 2;
        int y = graphics.guiHeight() - 29;

        final Identifier BAR_BG = Wandcraft.id("textures/gui/sprites/hud/energy_bar_bg.png");
        final Identifier BAR_FILL = Wandcraft.id("textures/gui/sprites/hud/energy_bar_fill.png");

        StoredSpell spell = player.getMainHandItem().getOrDefault(ModComponents.WAND_SPELLS, WandSpells.EMPTY).current();
        int color = spell == null ? 0xFF8888FF : spell.spell().color();

        graphics.blit(RenderPipelines.GUI_TEXTURED, BAR_BG, x, y, 0, 0, w, h, w, h);

        int filled = (int) (w * (ModAttachments.getEnergy(player) / ModAttachments.MAX_ENERGY));
        if (filled > 0) graphics.blit(RenderPipelines.GUI_TEXTURED, BAR_FILL, x, y, 0, 0, filled, h, w, h);

    }
}
