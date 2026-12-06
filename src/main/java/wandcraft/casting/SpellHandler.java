package wandcraft.casting;

@FunctionalInterface
public interface SpellHandler {
    boolean cast(CastContext ctx);
}
