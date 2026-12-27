package app.revanced.patches.chzzk.ad

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.revanced.patches.chzzk.common.utils.TWEAKS_CLASS
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Disables CHZZK advertisements, including live stream pre-roll, mid-roll and " +
        "post-roll ads and clip feed ads.",
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)
    extendWith("extensions/chzzk.mpe")

    execute {
        ApplyPlayerAdParamsFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->disableAds()Z
                move-result v0
                if-eqz v0, :original
                return-object p0
                :original
                nop
            """.trimIndent(),
        )
        AdEnterPlayerFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->disableAds()Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """.trimIndent(),
        )
        MapRecommendedCardsFingerprint.method.apply {
            val adTypeIndex = indexOfFirstInstructionOrThrow {
                getReference<StringReference>()?.string == "AD"
            }
            val adListAddIndex = indexOfFirstInstructionOrThrow(adTypeIndex + 1) {
                getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Ljava/util/ArrayList;" &&
                        reference.name == "add" &&
                        reference.parameterTypes == listOf("Ljava/lang/Object;")
                } == true
            }
            val addInsn = getInstruction<FiveRegisterInstruction>(adListAddIndex)
            val listReg = addInsn.registerC
            val itemReg = addInsn.registerD
            replaceInstruction(
                adListAddIndex,
                "invoke-static {v$listReg, v$itemReg}, $TWEAKS_CLASS->addCardIfAllowed(Ljava/util/ArrayList;Ljava/lang/Object;)Z",
            )
        }
    }
}
