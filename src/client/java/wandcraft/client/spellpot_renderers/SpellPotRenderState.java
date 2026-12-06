package wandcraft.client.spellpot_renderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class SpellPotRenderState extends BlockEntityRenderState {
    public final ItemStackRenderState[] parts = {new ItemStackRenderState(), new ItemStackRenderState(), new ItemStackRenderState()};
    public final ItemStackRenderState spell_bottle = new ItemStackRenderState();
    public float time;
    public float brewProgress;

}
