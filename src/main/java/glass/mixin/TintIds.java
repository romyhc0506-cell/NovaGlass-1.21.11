package glass.mixin;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.render.item.tint.TintSourceTypes;
import net.minecraft.client.render.item.tint.TintSource;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(TintSourceTypes.class)
public interface TintIds {
    @Accessor("ID_MAPPER")
    static Codecs.IdMapper<Identifier, MapCodec<? extends TintSource>> glass$ids() { throw new AssertionError(); }
}
