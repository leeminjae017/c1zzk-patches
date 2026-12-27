group = "app.chzzk"

patches {
    about {
        name = "C1ZZK Patches"
        description = "Custom Morphe patches for CHZZK (3.19.0)"
        source = "https://github.com/leeminjae017/c1zzk-patches"
        author = "leeminjae017"
        contact = "na"
        website = "https://github.com/leeminjae017/c1zzk-patches"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    implementation(libs.guava)
    implementation(libs.morphe.patches.library) {
        exclude(group = "com.github.MorpheApp.smali")
    }
    implementation(libs.jelf)
}
