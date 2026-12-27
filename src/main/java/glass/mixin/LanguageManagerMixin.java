package glass.mixin;

import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.client.resource.language.LanguageManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Keeps the in-game language picker focused on the three NovaGlass choices.
 * The custom ry_ry language is supplied by the mod's own lang resource.
 */
@Mixin(LanguageManager.class)
public abstract class LanguageManagerMixin {
    @Shadow
    @Final
    private Map<String, LanguageDefinition> languageDefs;

    @Inject(method = "getAllLanguages", at = @At("HEAD"), cancellable = true)
    private void novaglass$limitLanguageChoices(
            CallbackInfoReturnable<SortedMap<String, LanguageDefinition>> cir) {
        SortedMap<String, LanguageDefinition> choices = new TreeMap<>();

        LanguageDefinition english = languageDefs.get("en_us");
        LanguageDefinition russian = languageDefs.get("ru_ru");
        if (english != null) choices.put("en_us", english);
        if (russian != null) choices.put("ru_ru", russian);

        choices.put("ry_ry", new LanguageDefinition("ROMYHC", "Пацанский", false));
        cir.setReturnValue(choices);
    }
}
