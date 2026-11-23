package wandcraft.client.spellpot_renders;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class SpellPotRenderState extends BlockEntityRenderState {
    public final ItemStackRenderState[] itemStackRenderStates = {new ItemStackRenderState(), new ItemStackRenderState(), new ItemStackRenderState()};
    public float time;
    public float brewProgress;
}
