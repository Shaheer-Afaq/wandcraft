package wandcraft.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import wandcraft.Wandcraft;
import wandcraft.items.CrystalApple;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.mod_registerers.ModComponents;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;
import wandcraft.spells.SpellType;
import wandcraft.wand.StoredSpell;
import wandcraft.wand.Wand;
import wandcraft.wand.WandSpells;

import static wandcraft.mod_registerers.ModAttachments.*;

public class WandHudRenderer {

    public static void initialize() {
        HudElementRegistry.replaceElement(VanillaHudElements.INFO_BAR, original -> (graphics, delta) -> {
            Player player = Minecraft.getInstance().player;
            if (player == null || !(player.getMainHandItem().getItem() instanceof Wand) && !(player.getOffhandItem().getItem() instanceof Wand) &&
                    !(player.getMainHandItem().getItem() instanceof CrystalApple)) {
                original.extractRenderState(graphics, delta);
                return;
            }
            drawWandInfo(graphics, player);
        });
    }

    private static void drawWandInfo(GuiGraphicsExtractor g, Player player){
        int w = 182, h = 5;
        int x = g.guiWidth() / 2 - w / 2;
        int y = g.guiHeight() - 29;

        final Identifier BAR_BG = Wandcraft.id("textures/gui/sprites/hud/energy_bar_bg.png");
        final Identifier BAR_FILL = Wandcraft.id("textures/gui/sprites/hud/energy_bar_fill.png");

        ItemStack wand = player.getMainHandItem();
        if (!(wand.getItem() instanceof Wand)) wand = player.getOffhandItem();

        StoredSpell spell = wand.getOrDefault(ModComponents.WAND_SPELLS, WandSpells.EMPTY).current();
        int color = ARGB.opaque(spell == null ? 0xa3a3a3 : spell.spell().color());

        g.blit(RenderPipelines.GUI_TEXTURED, BAR_BG, x, y, 0, 0, w, h, w, h, ARGB.opaque(color));

        int costPx = (int) (w * (spell == null ? 0 : spell.cost() / ModAttachments.MAX_ENERGY));
        int energyPx = (int) ((w * (getEnergy(player) / ModAttachments.MAX_ENERGY)));
        int costDrawn = Math.min(costPx, energyPx);
        int energyDrawn = energyPx - costDrawn;

        int costColor = ARGB.setBrightness(color, (float) (Math.sin(player.level().getGameTime() * 0.4) * 0.2f + 0.8));

        if (energyDrawn > 0) g.blit(RenderPipelines.GUI_TEXTURED, BAR_FILL, x, y, 0, 0, energyDrawn, h, w, h, color);
        if (costDrawn > 0) g.blit(RenderPipelines.GUI_TEXTURED, BAR_FILL, x + energyDrawn, y, energyDrawn, 0, costDrawn , h, w, h, costColor);

        if (spell != null){
            Spell s = spell.spell();
            SpellType type = spell.type();
            SpellMod mod = spell.mod();

            Font font = Minecraft.getInstance().font;

            Component info = Component.translatable(s.getKey())
                    .append(Component.literal(" "))
                    .append(Component.translatable(type.getKey()))
                    .append(Component.literal(" "))
                    .append(Component.translatable(mod.getKey()))
                    .withColor(s.color())
                    .append(Component.literal(" " + spell.uses() + "/" + StoredSpell.MAX_USES).withColor(TextColor.GRAY));

            int tx = g.guiWidth()/2 - font.width(info)/2;
            int ty = y - 21;

            int padding = 2;
            int minX = tx - padding;
            int maxX = tx + font.width(info) + padding;

            int cooldownWidth = Math.toIntExact((maxX - minX) * Math.max(getCooldown(player) - player.level().getGameTime(), 0) / MAX_COOLDOWN);

            g.fill(minX, ty - padding, tx + font.width(info) + padding, ty + font.lineHeight + padding - 1, 0xFF1A1A2E);
            g.fill(minX, ty - padding, minX + cooldownWidth, ty + font.lineHeight + padding - 1, 0xFF636363);

            g.text(font, info, tx, ty, 0xFFFFFFFF, true);
        }

    }
}
