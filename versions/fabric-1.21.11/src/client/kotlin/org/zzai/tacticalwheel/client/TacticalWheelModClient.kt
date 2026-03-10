package org.zzai.tacticalwheel.client

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.minecraft.client.option.KeyBinding
import net.minecraft.client.util.InputUtil
import net.minecraft.component.DataComponentTypes
import net.minecraft.screen.slot.SlotActionType
import net.minecraft.util.Hand
import org.lwjgl.glfw.GLFW
import org.slf4j.LoggerFactory
import org.zzai.tacticalwheel.TacticalWheelMod

enum class MenuType {
    NONE, OFF_HAND, MAIN_HAND
}

object TacticalWheelModClient : ClientModInitializer {
    val LOGGER = LoggerFactory.getLogger(TacticalWheelMod.MOD_ID)

    var currentMenuType = MenuType.NONE
        private set
    var selectedSlot = -1
        private set

    // Default to true as per user request
    var isHotbarHidden = true
        private set

    // ── Food wheel state ────────────────────────────────
    var isFoodWheelOpen = false
        private set
    var foodSelectedIndex = -1
        private set
    var currentFoodItems: List<FoodEntry> = emptyList()
        private set

    // ── Auto-eat state ──────────────────────────────────
    private var autoEatPhase = AutoEatPhase.IDLE
    private var autoEatTicksRemaining = 0
    private var autoEatOrigFoodSlot = -1     // original inventory slot of food
    private var autoEatStartedUsing = false  // whether interactItem was called
    private const val AUTO_EAT_MAX_TICKS = 60

    private enum class AutoEatPhase {
        IDLE,       // not eating
        SWAP_WAIT,  // food swapped to off-hand, waiting 2 ticks for server sync
        EATING,     // actively eating (interactItem called, use key held)
        CLEANUP     // eating done, swap original off-hand back
    }

    val offhandKeyBinding: KeyBinding = KeyBindingHelper.registerKeyBinding(
        KeyBinding(
            "key.tacticalwheel.offhand",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            KeyBinding.Category.MISC
        )
    )

    val mainhandKeyBinding: KeyBinding = KeyBindingHelper.registerKeyBinding(
        KeyBinding(
            "key.tacticalwheel.mainhand",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            KeyBinding.Category.MISC
        )
    )

    val toggleHotbarKeyBinding: KeyBinding = KeyBindingHelper.registerKeyBinding(
        KeyBinding(
            "key.tacticalwheel.toggle_hotbar",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            KeyBinding.Category.MISC
        )
    )

    val foodWheelKeyBinding: KeyBinding = KeyBindingHelper.registerKeyBinding(
        KeyBinding(
            "key.tacticalwheel.food_wheel",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            KeyBinding.Category.MISC
        )
    )

    override fun onInitializeClient() {
        println("Initializing TacticalWheel Client-side")

        @Suppress("DEPRECATION")
        HudRenderCallback.EVENT.register(CustomHudOverlay())
        @Suppress("DEPRECATION")
        HudRenderCallback.EVENT.register(RadialMenuOverlay())
        @Suppress("DEPRECATION")
        HudRenderCallback.EVENT.register(FoodWheelOverlay())

        ClientTickEvents.END_CLIENT_TICK.register { client ->
            val window = client.window ?: return@register

            // Handle Hotbar Toggle (Z + L)
            while (toggleHotbarKeyBinding.wasPressed()) {
                if (InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_L)) {
                    isHotbarHidden = !isHotbarHidden
                    client.player?.sendMessage(net.minecraft.text.Text.literal("Hotbar visibility: ${if (isHotbarHidden) "Hidden" else "Shown"}"), true)
                }
            }

            // ── Auto-eat state machine ────────────────────
            if (autoEatPhase != AutoEatPhase.IDLE) {
                val player = client.player
                val interactionManager = client.interactionManager
                if (player == null || interactionManager == null) {
                    autoEatPhase = AutoEatPhase.IDLE
                    client.options.useKey.setPressed(false)
                    return@register
                }

                when (autoEatPhase) {
                    AutoEatPhase.SWAP_WAIT -> {
                        // Wait 2 ticks for server to process the swap
                        autoEatTicksRemaining--
                        if (autoEatTicksRemaining <= 0) {
                            // Start eating from off-hand
                            interactionManager.interactItem(player, Hand.OFF_HAND)
                            autoEatStartedUsing = true
                            autoEatPhase = AutoEatPhase.EATING
                            autoEatTicksRemaining = AUTO_EAT_MAX_TICKS
                        }
                    }
                    AutoEatPhase.EATING -> {
                        val offStack = player.offHandStack
                        val stillHasFood = !offStack.isEmpty && offStack.contains(DataComponentTypes.FOOD)

                        if (stillHasFood && autoEatTicksRemaining > 0) {
                            // Keep use key held to continue eating
                            client.options.useKey.setPressed(true)
                            autoEatTicksRemaining--
                        } else {
                            // Food consumed or timeout
                            client.options.useKey.setPressed(false)
                            autoEatPhase = AutoEatPhase.CLEANUP
                        }
                    }
                    AutoEatPhase.CLEANUP -> {
                        // Swap original off-hand item back
                        if (autoEatOrigFoodSlot >= 0) {
                            val syncId = player.playerScreenHandler.syncId
                            // Swap off-hand (button 40) with the original inventory slot
                            interactionManager.clickSlot(
                                syncId,
                                autoEatOrigFoodSlot,
                                40, // off-hand swap button
                                SlotActionType.SWAP,
                                player
                            )
                        }
                        autoEatPhase = AutoEatPhase.IDLE
                        autoEatTicksRemaining = 0
                        autoEatOrigFoodSlot = -1
                        autoEatStartedUsing = false
                    }
                    else -> {}
                }
                return@register
            }

            // ── Food wheel logic ────────────────────────────
            val foodPressed = foodWheelKeyBinding.isPressed

            if (foodPressed) {
                if (!isFoodWheelOpen && currentMenuType == MenuType.NONE && client.currentScreen == null) {
                    // Open food wheel
                    isFoodWheelOpen = true
                    foodSelectedIndex = -1
                    currentFoodItems = emptyList()
                    client.mouse.unlockCursor()
                    GLFW.glfwSetCursorPos(window.handle, window.width / 2.0, window.height / 2.0)
                }
             } else {
                if (isFoodWheelOpen) {
                    // Close food wheel and execute action
                    client.mouse.lockCursor()

                    if (foodSelectedIndex != -1 && foodSelectedIndex < currentFoodItems.size) {
                        val entry = currentFoodItems[foodSelectedIndex]
                        val player = client.player
                        val interactionManager = client.interactionManager

                        if (player != null && interactionManager != null) {
                            val syncId = player.playerScreenHandler.syncId
                            val foodSlot = entry.slot

                            // Swap the food into the OFF-HAND slot
                            // clickSlot with button=40 swaps the target slot with off-hand
                            if (foodSlot < 9) {
                                // Food in hotbar: hotbar slots are 36-44 in PlayerScreenHandler
                                interactionManager.clickSlot(
                                    syncId,
                                    36 + foodSlot,
                                    40,
                                    SlotActionType.SWAP,
                                    player
                                )
                                autoEatOrigFoodSlot = 36 + foodSlot
                            } else {
                                // Food in main inventory (slots 9-35)
                                interactionManager.clickSlot(
                                    syncId,
                                    foodSlot,
                                    40,
                                    SlotActionType.SWAP,
                                    player
                                )
                                autoEatOrigFoodSlot = foodSlot
                            }

                            // Enter swap-wait phase (2 ticks for server sync)
                            autoEatPhase = AutoEatPhase.SWAP_WAIT
                            autoEatTicksRemaining = 2
                            autoEatStartedUsing = false
                        }
                    }

                    isFoodWheelOpen = false
                    foodSelectedIndex = -1
                    currentFoodItems = emptyList()
                }
            }

            // ── Hotbar radial menu logic (existing) ─────────
            // Skip if food wheel is open
            if (isFoodWheelOpen) return@register

            val offhandPressed = offhandKeyBinding.isPressed
            val mainhandPressed = mainhandKeyBinding.isPressed
            
            val requestedMenu = when {
                offhandPressed -> MenuType.OFF_HAND
                mainhandPressed -> MenuType.MAIN_HAND
                else -> MenuType.NONE
            }

            if (requestedMenu != MenuType.NONE) {
                if (currentMenuType == MenuType.NONE && client.currentScreen == null) {
                    currentMenuType = requestedMenu
                    selectedSlot = -1
                    client.mouse.unlockCursor()
                    GLFW.glfwSetCursorPos(window.handle, window.width / 2.0, window.height / 2.0)
                } else if (currentMenuType != MenuType.NONE && currentMenuType != requestedMenu) {
                    currentMenuType = requestedMenu
                }
            } else {
                if (currentMenuType != MenuType.NONE) {
                    client.mouse.lockCursor()

                    if (selectedSlot != -1) {
                        val player = client.player
                        val interactionManager = client.interactionManager
                        
                        if (player != null && interactionManager != null) {
                            if (currentMenuType == MenuType.MAIN_HAND) {
                                player.inventory.selectedSlot = selectedSlot
                            } else if (currentMenuType == MenuType.OFF_HAND) {
                                val syncId = player.playerScreenHandler.syncId
                                val hotbarSlotIndex = 36 + selectedSlot
                                interactionManager.clickSlot(
                                    syncId,
                                    hotbarSlotIndex,
                                    40,
                                    SlotActionType.SWAP,
                                    player
                                )
                            }
                        }
                    }

                    currentMenuType = MenuType.NONE
                    selectedSlot = -1
                }
            }
        }
    }

    fun updateSelectedSlot(slot: Int) {
        selectedSlot = slot
    }

    fun updateFoodSelection(index: Int, items: List<FoodEntry>) {
        foodSelectedIndex = index
        currentFoodItems = items
    }
}
