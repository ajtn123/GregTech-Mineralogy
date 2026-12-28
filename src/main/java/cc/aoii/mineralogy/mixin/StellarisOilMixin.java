// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The independent pumpjack roll would create a second, unrelated reserve on first chunk inspection. */
@Mixin(targets = "org.exodusstudio.stellaris.common.oil.OilUtils", remap = false)
abstract class StellarisOilMixin {
    @Inject(method = "getRandomOilLevel()I", at = @At("HEAD"), cancellable = true)
    private static void mineralogy$onlyGeologicalReserves(CallbackInfoReturnable<Integer> result) {
        result.setReturnValue(0);
    }
}
