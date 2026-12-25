package com.therandomlabs.randompatches.mixin;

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
	@Redirect(method = "equals", at = @At(value = "INVOKE", target = "Ljava/util/Objects;equals(Ljava/lang/Object;Ljava/lang/Object;)Z", remap = false), remap = false)
	@SuppressWarnings("unchecked")
	private boolean randompatches$samePlayerHead(Object first, Object second) {
		return Objects.equals(first, second) || PlayerHeads.equal((Map<String, Tag>) first, (Map<String, Tag>) second);
	}
}
