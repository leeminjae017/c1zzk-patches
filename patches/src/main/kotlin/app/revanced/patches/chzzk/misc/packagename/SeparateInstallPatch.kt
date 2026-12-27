package app.revanced.patches.chzzk.misc.packagename

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.revanced.patches.chzzk.keybox.fixKeyBoxPatch
import app.revanced.patches.chzzk.shared.Constants.COMPATIBILITY_CHZZK
import org.w3c.dom.Element

@Suppress("unused")
val separateInstallPatch = patch(
    name = "CHZZK Quick separate install",
    description = "공식 앱을 보존하고 치지직 Quick으로 별도 설치",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CHZZK)
    dependsOn(fixKeyBoxPatch)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val from = "com.navercorp.game.android.community"
            val to = "com.navercorp.game.android.quickemoji"
            check(doc.documentElement.getAttribute("package") == from)
            doc.documentElement.setAttribute("package", to)

            val all = doc.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val node = all.item(i) as Element
                if (node.tagName == "application") node.setAttribute("android:label", "치지직 Quick")
                for (attr in listOf(
                    "android:authorities",
                    "android:permission",
                    "android:readPermission",
                    "android:writePermission",
                    "android:name",
                )) {
                    val value = node.getAttribute(attr)
                    if (
                        value.startsWith("$from.") &&
                        (attr != "android:name" || node.tagName in listOf("permission", "uses-permission"))
                    ) {
                        node.setAttribute(attr, to + value.removePrefix(from))
                    }
                }
            }
        }
    }
}
