package dev.muon.bmcpalegardenpatcher.mixin;

import dev.muon.bmcpalegardenpatcher.BuildInfo;
import dev.muon.bmcpalegardenpatcher.Remapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 1.21+: parse / fromNamespaceAndPath go through createUntrusted, but tryParse goes through
 * tryBySeparator, which calls the constructor itself. Entity and block entity ids use tryParse,
 * so both have to be hooked. (Upstream only hooks createUntrusted, and with @ModifyArgs, whose
 * generated classes are avoided here because they are fragile on module-based loaders.)
 */
@Mixin(targets = BuildInfo.IDENTIFIER, remap = false)
public class IdentifierMixin {
    @ModifyArg(
        method = {BuildInfo.CREATE_UNTRUSTED, BuildInfo.TRY_BY_SEPARATOR},
        at = @At(value = "INVOKE", target = "<init>(Ljava/lang/String;Ljava/lang/String;)V", remap = false),
        index = 1,
        remap = false
    )
    private static String bmcpalegardenpatcher$remapPath(String namespace, String path) {
        String[] target = Remapper.remap(namespace, path);
        return target == null ? path : target[1];
    }
}
