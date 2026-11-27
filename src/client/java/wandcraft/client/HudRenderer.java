package wandcraft.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import wandcraft.Wandcraft;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.mod_registerers.ModComponents;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellMod;
import wandcraft.spells.SpellType;
import wandcraft.wand.PlayerMagic;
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
            drawWandInfo(graphics, player);
        });
    }


    private static void drawWandInfo(GuiGraphicsExtractor g, Player player){
        int w = 182, h = 5;
        int x = g.guiWidth() / 2 - w / 2;
        int y = g.guiHeight() - 29;

        final Identifier BAR_BG = Wandcraft.id("textures/gui/sprites/hud/energy_bar_bg.png");
        final Identifier BAR_FILL = Wandcraft.id("textures/gui/sprites/hud/energy_bar_fill.png");
//        final Identifier BAR_COOLDOWN = Wandcraft.id("textures/gui/sprites/hud/energy_bar_fill.png");

        StoredSpell spell = player.getMainHandItem().getOrDefault(ModComponents.WAND_SPELLS, WandSpells.EMPTY).current();
        int color = ARGB.opaque(spell == null ? 0xFF8888FF : spell.spell().color());

        g.blit(RenderPipelines.GUI_TEXTURED, BAR_BG, x, y, 0, 0, w, h, w, h, ARGB.opaque(color));

        int cost = (int) (w * (spell == null ? 0 : spell.cost() / ModAttachments.MAX_ENERGY));
        int filled = (int) (w * (PlayerMagic.getEnergy(player) / ModAttachments.MAX_ENERGY)) - cost;

        int costColor = ARGB.setBrightness(color, (float) (Math.sin(player.level().getGameTime() * 0.4) * 0.2f + 0.8));

        if (filled > 0) g.blit(RenderPipelines.GUI_TEXTURED, BAR_FILL, x, y, 0, 0, filled, h, w, h, color);
        if (cost > 0) g.blit(RenderPipelines.GUI_TEXTURED, BAR_FILL, x + filled, y, filled, 0, cost, h, w, h, costColor);


        int cooldown = (int) (w * PlayerMagic.getCooldownLeft(player) / ModAttachments.MAX_COOLDOWN);

//        g.fill();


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
                    .withStyle(ChatFormatting.BOLD).withColor(s.color());

            int tx = g.guiWidth()/2 - font.width(info)/2;
            int ty = y - 21;

            int padding = 2;

            g.fill(tx - padding, ty - padding, tx + font.width(info) + padding, ty + font.lineHeight + padding - 1, 0xB0101020);

            g.text(font, info, tx, ty, 0xFFFFFFFF, true);
        }

    }
}
