package app.revanced.patches.chzzk.quickemoji

import app.morphe.patcher.Fingerprint

internal object LiveChatComposeFingerprint : Fingerprint(
    definingClass = "Lpc4;",
    name = "a",
)

internal object StreamingLiveChatComposeFingerprint : Fingerprint(
    definingClass = "Ljc9;",
    name = "a",
)

internal object ChatBottomInsetFingerprint : Fingerprint(
    definingClass = "Ldv0;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
)

internal object ProfileDrawerMenuFingerprint : Fingerprint(
    definingClass = "Lgd;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("AppDrawer_CHZZK_Laboratory"),
)

internal object HomeTopBarFingerprint : Fingerprint(
    definingClass = "Leoa;",
    name = "a",
)

internal object EmojiSelectFingerprint : Fingerprint(
    definingClass = "Ldw1;",
    name = "R",
    parameters = listOf("Lnp2;", "Lij8;"),
)

internal object ChatEditorActionFingerprint : Fingerprint(
    definingClass = "Lh34;",
    name = "onEditorAction",
)

internal object ChatKeyFingerprint : Fingerprint(
    definingClass = "Li34;",
    name = "onKey",
)

internal object EmojiTrayHeaderFingerprint : Fingerprint(
    definingClass = "Lid;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
)

internal object SubEmojiTrayHeaderFingerprint : Fingerprint(
    definingClass = "Lwu1;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
)

internal object KeyboardHideFingerprint : Fingerprint(
    definingClass = "Lv34;",
    name = "L",
    parameters = listOf("Z"),
)
