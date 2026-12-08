package wandcraft.items;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import wandcraft.mod_registerers.ModAttachments;

import static wandcraft.mod_registerers.ModAttachments.MAX_ENERGY;
import static wandcraft.mod_registerers.ModAttachments.getEnergy;

public class CrystalApple extends Item {

    public CrystalApple(Properties properties) {
        super(properties.stacksTo(16).food(new FoodProperties(0, 0, true)));
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        if (getEnergy(player) > 75f) return InteractionResult.FAIL;
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(final ItemStack itemStack, final Level level, final LivingEntity entity) {
        ItemStack result = super.finishUsingItem(itemStack, level, entity);
        if (entity instanceof ServerPlayer player ){
            player.setAttached(ModAttachments.ENERGY, Math.min(getEnergy(player) + 25f, MAX_ENERGY));
            ((ServerLevel) level).sendParticles(new DustParticleOptions(0x45eaf9, 1),
                    player.getX(), player.getY() + 1, player.getZ(), 20, 0.4, 0.5, 0.4, 0.02);
            level.playSound(null, player.blockPosition(), SoundEvents.ALLAY_ITEM_GIVEN,  SoundSource.PLAYERS, 1.5F, 1.2F);
        }
        return result;
    }
}
