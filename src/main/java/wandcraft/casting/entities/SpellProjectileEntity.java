package wandcraft.casting.entities;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import wandcraft.Wandcraft;
import wandcraft.casting.CastContext;
import wandcraft.spells.Spell;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class SpellProjectileEntity extends ThrowableItemProjectile {
//
//    private Spell spell = Spell.NONE;
//    private CastContext ctx;
//    private float gravity = 0f;
    private BiConsumer<HitResult, SpellProjectileEntity> onImpact;
    private Consumer<SpellProjectileEntity> onTick;

    public SpellProjectileEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    public void init(CastContext ctx, Spell spell, boolean noGravity, Consumer<SpellProjectileEntity> onTick, BiConsumer<HitResult, SpellProjectileEntity> onHit) {
//        this.ctx = ctx;
//        this.spell = spell;
//        this.gravity = gravity;
        this.onImpact = onHit;
        this.onTick = onTick;
        setOwner(ctx.caster);
        if (noGravity) setNoGravity(true);

        ItemStack stack = new ItemStack(Items.SNOWBALL);
        stack.set(DataComponents.ITEM_MODEL, Wandcraft.id(spell.getSerializedName() + "_projectile"));
        setItem(stack);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (onTick == null || onImpact == null) {
            discard();
            return;
        }
        onTick.accept(this);
    }

    @Override
    protected void onHit(HitResult hitResult){
        super.onHit(hitResult);
        if (level().isClientSide() || onImpact == null) return;
        onImpact.accept(hitResult, this);
        discard();
    }
}
