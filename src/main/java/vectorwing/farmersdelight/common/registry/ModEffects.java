package vectorwing.farmersdelight.common.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import vectorwing.farmersdelight.compat.DeferredRegister;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.effect.NourishmentEffect;
import vectorwing.farmersdelight.common.effect.ComfortEffect;

public class ModEffects
{
	public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, FarmersDelight.MODID);

	public static final Holder<MobEffect> NOURISHMENT = EFFECTS.registerHolder("nourishment", NourishmentEffect::new);
	public static final Holder<MobEffect> COMFORT = EFFECTS.registerHolder("comfort", ComfortEffect::new);
}
