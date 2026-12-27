package app.revanced.patches.chzzk.cheatkey

import app.morphe.patcher.patch.patch
import app.revanced.patches.chzzk.common.utils.forceBooleanGetterTrueIf
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK

@Suppress("unused")
val unlockCheatKeyPatch = patch(
    name = "Unlock cheat key",
    description = "Unlocks CHZZK cheat key subscription benefits without an active subscription.",
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)
    extendWith("extensions/chzzk.mpe")

    execute {
        CheatKeyStatusFingerprint.classDef.forceBooleanGetterTrueIf("subscribing", "applyUnlockCheatKey")
        StreamingChannelMyInfoFingerprint.classDef.forceBooleanGetterTrueIf("cheatKey", "applyUnlockCheatKey")
    }
}
