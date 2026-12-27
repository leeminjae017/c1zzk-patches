package app.revanced.patches.chzzk.homebanner

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.revanced.patches.chzzk.common.utils.TWEAKS_CLASS
import app.revanced.patches.chzzk.common.utils.forceBooleanGetterFalseIf
import app.revanced.patches.chzzk.common.utils.forceObjectGetterNullIf
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideHomeBannerPatch = patch(
    name = "Hide home banners",
    description = "Hides promotional banners on the CHZZK home recommend tab, including the top " +
        "banner carousel and the in-feed event and image banners.",
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)
    extendWith("extensions/chzzk.mpe")

    execute {
        StreamingHomeBannersFingerprint.classDef.forceObjectGetterNullIf("banners", "applyHideHomeBannerObj")
        TopicBannerRowsFingerprint.let {
            val indices = it.instructionMatches.map { banner ->
                it.method.indexOfFirstInstructionReversedOrThrow(banner.index, Opcode.INSTANCE_OF)
            }.distinct().sortedDescending()
            indices.forEach { index ->
                val register = it.method.getInstruction<TwoRegisterInstruction>(index).registerA
                it.method.addInstructions(
                    index + 1,
                    """
                        invoke-static/range {v$register .. v$register}, $TWEAKS_CLASS->allowHomeBanner(Z)Z
                        move-result v$register
                    """.trimIndent(),
                )
            }
        }
        FootballCampaignFingerprint.classDef.forceBooleanGetterFalseIf("exposure", "applyHideHomeBannerBool")
    }
}
