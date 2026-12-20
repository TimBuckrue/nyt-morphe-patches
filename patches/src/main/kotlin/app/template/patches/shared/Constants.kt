package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {

    val NYT_GAMES_COMPATIBILITY = Compatibility(
        name = "NYT Games",
        packageName = "com.nytimes.crossword",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3C9C3C,
        targets = listOf(AppTarget(version = "6.53.0", versionCode = 6428696))
    )
}
