package app.revanced.patches.chzzk.pip

import app.morphe.patcher.Fingerprint

private const val RENDER_VIEW = "Lcom/naver/prismplayer/video/RenderView;"

// Obfuscated names below are the CHZZK 3.19.0 ones.

/** Clip button composable in the player controls. */
internal object ClipButtonFingerprint : Fingerprint(
    definingClass = "Loe4;",
    name = "e",
    parameters = listOf(
        "Landroidx/compose/ui/Modifier;",
        "Lii4;",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
)

internal object SetPlayerSurfaceFingerprint : Fingerprint(
    definingClass = RENDER_VIEW,
    name = "setPlayerSurface",
    parameters = listOf("Landroid/view/Surface;"),
)

internal object VideoSizeChangedFingerprint : Fingerprint(
    definingClass = RENDER_VIEW,
    name = "onVideoSizeChanged",
    parameters = listOf("I", "I", "I", "F"),
)

internal object PlayerStateChangedFingerprint : Fingerprint(
    definingClass = RENDER_VIEW,
    name = "onStateChanged",
    parameters = listOf("Lcom/naver/prismplayer/player/PrismPlayer\$State;"),
)

internal object DetachPlayerFingerprint : Fingerprint(
    definingClass = RENDER_VIEW,
    name = "k",
    parameters = listOf(),
)

/** Suspends the player when the main activity stops. */
internal object SuspendPlayerFingerprint : Fingerprint(
    definingClass = "Ltu6;",
    name = "h0",
    parameters = listOf(),
)

internal object UserLeaveHintFingerprint : Fingerprint(
    definingClass = "Lmp6;",
    name = "onUserLeaveHint",
    parameters = listOf(),
)

/** Updates the main activity's own PiP params; the boolean allows auto-enter. */
internal object UpdatePipParamsFingerprint : Fingerprint(
    definingClass = "Lfs6;",
    name = "j",
    parameters = listOf("Lcom/naver/prismplayer/ui/PrismPlayerView;", "Z"),
)
