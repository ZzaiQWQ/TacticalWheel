package org.zzai.tacticalwheel

import net.fabricmc.api.ModInitializer
import org.slf4j.LoggerFactory

object TacticalWheelMod : ModInitializer {
    val MOD_ID = "tacticalwheel"
    val LOGGER = LoggerFactory.getLogger(MOD_ID)

    override fun onInitialize() {
        LOGGER.info("Initializing TacticalWheel Mod!")
    }
}
