package app.revanced.patches.chzzk.pip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val PIP_CLASS = "Lapp/revanced/extension/chzzk/quickemoji/PipPlayer;"
private const val PIP_ACTIVITY = "app.revanced.extension.chzzk.quickemoji.PipActivity"

@Suppress("unused")
val pipButtonPatch = patch(
    name = "CHZZK PiP button",
    description = "클립 버튼 왼쪽에 앱과 함께 볼 수 있는 PiP 버튼 추가",
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)
    extendWith("extensions/chzzk.mpe")

    execute {
        document("AndroidManifest.xml").use { doc ->
            val activity = doc.createElement("activity")
            for ((name, value) in mapOf(
                "name" to PIP_ACTIVITY,
                "exported" to "false",
                // Translucent, so nothing flashes over the app before the window shrinks into PiP.
                "theme" to "@android:style/Theme.Translucent.NoTitleBar",
                "taskAffinity" to "app.revanced.chzzk.pip",
                "supportsPictureInPicture" to "true",
                "resizeableActivity" to "true",
                "excludeFromRecents" to "true",
                "configChanges" to "orientation|screenSize|smallestScreenSize|screenLayout|density|uiMode|keyboard|keyboardHidden|navigation",
            )) activity.setAttribute("android:$name", value)
            doc.getElementsByTagName("application").item(0).appendChild(activity)
        }

        ClipButtonFingerprint.method.apply {
            val ins = implementation!!.instructions
            // First read of the theme: start of the "not skipped" branch, inside the restart group.
            val idx = ins.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT &&
                    (it as ReferenceInstruction).reference.toString().startsWith("Lpm8;->a:")
            }
            check(idx >= 0)
            val group = ins.indexOfFirst {
                it.opcode == Opcode.INVOKE_INTERFACE &&
                    (it as ReferenceInstruction).reference.toString() ==
                    "Landroidx/compose/runtime/Composer;->i(I)Landroidx/compose/runtime/Composer;"
            }
            val composer = (ins[group + 1] as OneRegisterInstruction).registerA
            addInstructions(idx, "invoke-static/range {v$composer .. v$composer}, $PIP_CLASS->addButton(Ljava/lang/Object;)V")
        }

        SetPlayerSurfaceFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $PIP_CLASS->holdSurface(Ljava/lang/Object;Landroid/view/Surface;)Z
                move-result v0
                if-eqz v0, :pass
                return-void
                :pass
                nop
            """.trimIndent(),
        )
        VideoSizeChangedFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, $PIP_CLASS->videoSizeChanged(Ljava/lang/Object;II)V",
        )
        PlayerStateChangedFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $PIP_CLASS->playerStateChanged(Ljava/lang/Object;)V",
        )
        DetachPlayerFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $PIP_CLASS->playerDetached(Ljava/lang/Object;)V",
        )

        // While our window is up the main activity must neither suspend the player nor enter PiP itself.
        for ((fingerprint, index) in listOf(
            SuspendPlayerFingerprint to 0,
            UserLeaveHintFingerprint to 1, // after super.onUserLeaveHint()
        )) {
            fingerprint.method.addInstructions(
                index,
                """
                    invoke-static {}, $PIP_CLASS->isActive()Z
                    move-result v0
                    if-eqz v0, :pass
                    return-void
                    :pass
                    nop
                """.trimIndent(),
            )
        }
        UpdatePipParamsFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $PIP_CLASS->isActive()Z
                move-result v0
                if-eqz v0, :pass
                const/4 p2, 0x0
                :pass
                nop
            """.trimIndent(),
        )
    }
}
