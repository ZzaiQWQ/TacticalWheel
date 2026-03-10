package org.zzai.tacticalwheel.client.mixin

import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.hud.InGameHud
import net.minecraft.client.render.RenderTickCounter
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo
import org.zzai.tacticalwheel.client.TacticalWheelModClient

@Mixin(InGameHud::class)
class InGameHudMixin {
    @Inject(method = ["renderHotbar"], at = [At("HEAD")], cancellable = true)
    fun onRenderHotbar(context: DrawContext, tickCounter: RenderTickCounter, ci: CallbackInfo) {
        if (TacticalWheelModClient.isHotbarHidden) {
            ci.cancel()
        }
    }

    @Inject(method = ["renderStatusBars"], at = [At("HEAD")], cancellable = true)
    fun onRenderStatusBars(context: DrawContext, ci: CallbackInfo) {
        // Cancel vanilla health + hunger + armor bars â€?we draw our own
        ci.cancel()
    }

    @Inject(method = ["renderMainHud"], at = [At("HEAD")], cancellable = true)
    fun onRenderMainHud(context: DrawContext, tickCounter: RenderTickCounter, ci: CallbackInfo) {
        // Cancel vanilla main HUD (includes exp bar) â€?we draw our own
        // Note: this also cancels hotbar, held item tooltip, etc.
        // We only want to cancel this when hotbar is hidden to also hide the exp bar
        if (TacticalWheelModClient.isHotbarHidden) {
            ci.cancel()
        }
    }
}
