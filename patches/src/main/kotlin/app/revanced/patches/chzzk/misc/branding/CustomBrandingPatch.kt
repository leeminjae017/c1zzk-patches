package app.revanced.patches.chzzk.misc.branding

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK
import org.w3c.dom.Element

@Suppress("unused")
val customBrandingPatch = patch(
    name = "Custom branding",
    description = "앱 이름을 치지직+로 변경하고 기본 아이콘을 적용합니다",
) {
    compatibleWith(COMPATIBILITY_CHZZK)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: error("application element not found")
            app.setAttribute("android:label", "치지직+")
            app.setAttribute("android:icon", "@mipmap/ic_launcher")
            if (app.hasAttribute("android:roundIcon")) {
                app.setAttribute("android:roundIcon", "@mipmap/ic_launcher")
            }
        }
    }
}
