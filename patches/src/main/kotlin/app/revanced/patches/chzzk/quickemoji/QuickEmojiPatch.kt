package app.revanced.patches.chzzk.quickemoji

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/revanced/extension/chzzk/quickemoji/Quick;"
private const val SETTINGS_CLASS = "Lapp/revanced/extension/chzzk/quickemoji/MorpheSettings;"

@Suppress("unused")
val quickEmojiPatch = patch(
    name = "CHZZK Quick Emoji",
    description = "라이브 채팅 즐겨찾기와 키워드 자동완성",
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)
    extendWith("extensions/chzzk.mpe")

    execute {
        LiveChatComposeFingerprint.method.apply {
            check(parameterTypes[2].toString() == "Lv34;")
            val ins = implementation!!.instructions
            val idx = ins.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST &&
                    (it as ReferenceInstruction).reference.toString() == "Landroidx/compose/runtime/State;"
            }
            check(idx >= 0 && (ins[idx] as OneRegisterInstruction).registerA == 4)
            addInstructions(idx + 1, "invoke-static {v4}, $EXTENSION_CLASS->theme(Ljava/lang/Object;)V")
            addInstructions(0, "invoke-static/range {p2 .. p2}, $EXTENSION_CLASS->bind(Ljava/lang/Object;)V")
        }

        StreamingLiveChatComposeFingerprint.method.apply {
            check(parameterTypes[1].toString() == "Lll9;")
            val ins = implementation!!.instructions
            val idx = ins.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST &&
                    (it as ReferenceInstruction).reference.toString() == "Landroidx/compose/runtime/State;"
            }
            check(idx >= 0)
            val stateReg = (ins[idx] as OneRegisterInstruction).registerA

            // R.drawable.ds_ico_emoticon = 0x7f080445 -> inject Quick Emoji heart toggle right BEFORE native emoji button
            val emojiIconIdx = ins.indexOfFirst {
                it.opcode == Opcode.CONST &&
                    (it as WideLiteralInstruction).wideLiteral == 0x7f080445L
            }
            check(emojiIconIdx >= 0)
            val painterIdx = (emojiIconIdx until ins.size).firstOrNull { i ->
                ins[i].opcode == Opcode.INVOKE_STATIC &&
                    (ins[i] as ReferenceInstruction).reference.toString()
                        .startsWith("Landroidx/compose/ui/res/PainterResources_androidKt;->a(")
            } ?: error("PainterResources_androidKt.a after ds_ico_emoticon not found")
            val composerReg = (ins[painterIdx] as FiveRegisterInstruction).registerE

            addInstructions(
                emojiIconIdx,
                "invoke-static/range {v$composerReg .. v$composerReg}, $EXTENSION_CLASS->addChatBarButtons(Ljava/lang/Object;)V",
            )
            addInstructions(idx + 1, "invoke-static/range {v$stateReg .. v$stateReg}, $EXTENSION_CLASS->theme(Ljava/lang/Object;)V")
            addInstructions(0, "invoke-static/range {p1 .. p1}, $EXTENSION_CLASS->bind(Ljava/lang/Object;)V")
        }

        ChatBottomInsetFingerprint.method.apply {
            val ins = implementation!!.instructions
            val idx = ins.indexOfFirst {
                it.opcode == Opcode.INVOKE_INTERFACE &&
                    (it as ReferenceInstruction).reference.toString() ==
                    "Landroidx/compose/runtime/State;->getValue()Ljava/lang/Object;"
            }
            check(idx >= 0)
            addInstructions(
                idx,
                """
                    invoke-static {v4, v0}, $EXTENSION_CLASS->inset(Ljava/lang/Object;F)F
                    move-result v0
                """.trimIndent(),
            )
        }

        ProfileDrawerMenuFingerprint.method.apply {
            val ins = implementation!!.instructions
            val labIdx = ins.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as? StringReference)?.string ==
                    "AppDrawer_CHZZK_Laboratory"
            }
            check(labIdx >= 0 && labIdx + 1 < ins.size)
            val scopeReg = (ins[labIdx + 1] as FiveRegisterInstruction).registerC
            addInstructions(
                labIdx + 2,
                """
                    iget-object v0, p0, Lgd;->X:Landroid/content/Context;
                    invoke-static {v$scopeReg, v0}, $SETTINGS_CLASS->addDrawerItem(Ljava/lang/Object;Landroid/content/Context;)V
                """.trimIndent(),
            )
        }

        HomeTopBarFingerprint.method.apply {
            val ins = implementation!!.instructions
            // R.drawable.ico_cheeze_h28 = 0x7f08071b
            val cheeseIconIdx = ins.indexOfFirst {
                it.opcode == Opcode.CONST &&
                    (it as WideLiteralInstruction).wideLiteral == 0x7f08071bL
            }
            check(cheeseIconIdx >= 0 && cheeseIconIdx + 1 < ins.size)
            val composerReg = (ins[cheeseIconIdx + 1] as FiveRegisterInstruction).registerE
            addInstructions(
                cheeseIconIdx,
                "invoke-static/range {v$composerReg .. v$composerReg}, $SETTINGS_CLASS->addHomeTopBarButton(Ljava/lang/Object;)V",
            )
        }

        EmojiSelectFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, $EXTENSION_CLASS->learn(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        EmojiTrayHeaderFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget v1, v0, Lid;->V:I
                const/16 v2, 0x11
                if-ne v1, v2, :orig
                iget-object v1, v0, Lid;->X:Ljava/lang/Object;
                iget-object v0, v0, Lid;->W:Ljava/lang/Object;
                move-object/from16 v2, p2
                move-object/from16 v3, p3
                invoke-static {v0, v1, v2, v3}, $EXTENSION_CLASS->renderEmojiTrayHeader(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :orig
                return-object v0
                :orig
                nop
            """.trimIndent(),
        )

        SubEmojiTrayHeaderFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p2
                move-object/from16 v2, p3
                invoke-static {v0, v1, v2}, $EXTENSION_CLASS->renderSubEmojiTrayHeader(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :orig
                return-object v0
                :orig
                nop
            """.trimIndent(),
        )

        KeyboardHideFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->shouldSuppressKeyboardHide(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :allow
                return-void
                :allow
                nop
            """.trimIndent(),
        )

        for ((fingerprint, scratch) in listOf(
            // h34 immediately overwrites the unused event register. i34 has four locals.
            ChatEditorActionFingerprint to "p3",
            ChatKeyFingerprint to "v0",
        )) {
            fingerprint.method.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p3}, $EXTENSION_CLASS->confirm(Landroid/view/View;ILandroid/view/KeyEvent;)Z
                    move-result $scratch
                    if-eqz $scratch, :pass
                    return $scratch
                    :pass
                    nop
                """.trimIndent(),
            )
        }
    }
}
