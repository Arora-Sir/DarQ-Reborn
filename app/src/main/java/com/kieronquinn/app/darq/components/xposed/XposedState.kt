package com.kieronquinn.app.darq.components.xposed

import com.kieronquinn.app.darq.model.xposed.XposedSelfHooks

// NOTE: DarQ ships a legacy Xposed entry for old frameworks and a LibXposed entry for LSPosed 2.x and Vector.
// NOTE: The legacy entry proves itself through a self-hook in DarQ's own process, the modern one through the framework service binding.
// NOTE: The legacy entry reads settings from a shared file, which LSPosed 2.3.0 is set to stop providing.
// NOTE: A module that cannot read the settings darkens nothing, so DarQ then keeps darkening through Shizuku or root.
object XposedState {

    // NOTE: The settings store sets this when the framework refuses the shared file, which happens before any caller reads the state.
    @Volatile
    var isSharedFileRefused = false

    private val isLegacyOn: Boolean
        get() = XposedSelfHooks.isXposedModuleEnabled()

    val isActive: Boolean
        get() = XposedBridge.isActiveNow || (isLegacyOn && !isSharedFileRefused)

    val isBlocked: Boolean
        get() = !XposedBridge.isActiveNow && isLegacyOn && isSharedFileRefused

}
