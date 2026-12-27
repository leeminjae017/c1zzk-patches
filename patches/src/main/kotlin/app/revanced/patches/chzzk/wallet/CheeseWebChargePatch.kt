package app.revanced.patches.chzzk.wallet

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.revanced.patches.chzzk.common.utils.TWEAKS_CLASS
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK

internal object WalletCheeseChargeFingerprint : Fingerprint(
    definingClass = "Lqs7;",
    name = "e",
    parameters = listOf(
        "Landroidx/compose/ui/Modifier;",
        "J",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
)

@Suppress("unused")
val cheeseWebChargePatch = patch(
    name = "Cheese web charge",
    description = "Opens CHZZK web cheese charge page when tapping Charge in My Cheese.",
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)
    extendWith("extensions/chzzk.mpe")

    execute {
        // Parameters: p0=Modifier, p1..p2=long, p3=Function0, p4=Composer, p5=int
        WalletCheeseChargeFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p3 .. p4}, $TWEAKS_CLASS->wrapCheeseCharge(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Lkotlin/jvm/functions/Function0;
                move-object/from16 p3, v0
            """.trimIndent(),
        )
    }
}
