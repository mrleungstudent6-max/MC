package dev.muon.bmcpalegardenpatcher.mixin;

import dev.muon.bmcpalegardenpatcher.BuildInfo;
import dev.muon.bmcpalegardenpatcher.Remapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 1.18.2 - 1.20.1: every parsed id goes through ResourceLocation(String), which calls this(String[]). */
@Mixin(targets = BuildInfo.IDENTIFIER, remap = false)
public class IdentifierMixin {
    @ModifyArg(
        method = "<init>(Ljava/lang/String;)V",
        at = @At(value = "INVOKE", target = "<init>([Ljava/lang/String;)V", remap = false),
        remap = false
    )
    private static String[] bmcpalegardenpatcher$remap(String[] decomposed) {
        String[] target = Remapper.remap(decomposed[0], decomposed[1]);
        return target == null ? decomposed : target;
    }
}
