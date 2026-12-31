package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VINTED = Compatibility(
        name = "Vinted",
        packageName = "fr.vinted",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x007782,
        signatures = setOf("a06a617e8c14a1ea65f64d6e7930399b451a001ca887c14ca409d1878e1b2e5b"),
        targets = listOf(
            AppTarget(
                version = "26.50.1",
                minSdk = 32
            )
        )
    )
}
