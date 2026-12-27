package app.revanced.patches.chzzk.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.revanced.patches.chzzk.common.utils.TWEAKS_CLASS
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object BottomTabsLoopFingerprint : Fingerprint(
    definingClass = "Lgf;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
)

internal object BottomBarSurfaceFingerprint : Fingerprint(
    definingClass = "Lvf;",
    name = "c",
)

internal object MainNavHostFingerprint : Fingerprint(
    definingClass = "Lvf;",
    name = "b",
)

internal object NavigateDestinationFingerprint : Fingerprint(
    definingClass = "Lz76;",
    name = "b",
    parameters = listOf("Landroidx/navigation/NavController;", "Lv66;"),
)

@Suppress("unused")
val hideBottomTabsPatch = patch(
    name = "Hide bottom tabs",
    description = "Allows toggling individual bottom navigation tabs and hiding the bottom bar when only one tab remains.",
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)
    extendWith("extensions/chzzk.mpe")

    execute {
        BottomTabsLoopFingerprint.method.apply {
            val ins = implementation!!.instructions
            val listGetIdx = ins.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT &&
                    ((it as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                        ref.definingClass == "Ly86;" && ref.name == "b"
                    } == true
            }
            check(listGetIdx >= 0)
            val listReg = (ins[listGetIdx] as OneRegisterInstruction).registerA
            addInstructions(
                listGetIdx + 1,
                """
                    invoke-static/range {v$listReg .. v$listReg}, $TWEAKS_CLASS->filterBottomTabs(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$listReg
                """.trimIndent(),
            )
        }

        BottomBarSurfaceFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $TWEAKS_CLASS->shouldHideBottomBar()Z
                move-result v0
                if-eqz v0, :show
                return-void
                :show
                nop
            """.trimIndent(),
        )

        MainNavHostFingerprint.method.apply {
            val ins = implementation!!.instructions
            val y86cIdx = ins.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT &&
                    ((it as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                        ref.definingClass == "Ly86;" && ref.name == "c"
                    } == true
            }
            check(y86cIdx >= 0)
            val routeCallIdx = (y86cIdx until ins.size).first { i ->
                ins[i].opcode == Opcode.INVOKE_STATIC &&
                    ((ins[i] as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Ln76;" && ref.name == "b"
                    } == true
            }
            val routeMoveIdx = routeCallIdx + 1
            val routeReg = (ins[routeMoveIdx] as OneRegisterInstruction).registerA
            addInstructions(
                routeMoveIdx + 1,
                """
                    invoke-static/range {v$routeReg .. v$routeReg}, $TWEAKS_CLASS->resolveStartRoute(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$routeReg
                """.trimIndent(),
            )
            addInstructions(
                0,
                """
                    invoke-static/range {p4 .. p4}, $TWEAKS_CLASS->redirectHiddenTab(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Lv66;
                    move-object/from16 p4, v0
                """.trimIndent(),
            )
        }

        NavigateDestinationFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $TWEAKS_CLASS->redirectHiddenTab(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Lv66;
                move-object/from16 p1, v0
            """.trimIndent(),
        )
    }
}
