package com.therandomlabs.randompatches.mixin;

import com.therandomlabs.randompatches.RandomPatches;
import com.therandomlabs.randompatches.config.RPConfig;
import com.therandomlabs.randompatches.util.PlayerHeads;
import java.util.Map;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CompoundTag.class)
public abstract class CompoundTagMixin {
	@Redirect(method = "equals", remap = false, at = @At(value = "INVOKE", target = "Ljava/util/Objects;equals(Ljava/lang/Object;Ljava/lang/Object;)Z", remap = false))
	@SuppressWarnings("unchecked")
	private boolean randompatches$stackHeads(Object first, Object second) {
		if (Objects.equals(first, second)) return true;
		RPConfig.PlayerHeadStackingFixMode mode = RandomPatches.config().miscBugFixes.fixPlayerHeadStacking;
		return mode != RPConfig.PlayerHeadStackingFixMode.DISABLED
				&& PlayerHeads.same((Map<String, Tag>) first, (Map<String, Tag>) second, mode == RPConfig.PlayerHeadStackingFixMode.REQUIRE_SAME_PLAYER);
	}
}
