package app.template.patches.vinted.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VINTED

@Suppress("unused")
val blockForcedUpdatesPatch = patch(
    name = "Block forced updates",
    description = "Suppresses the forced app update dialog.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VINTED)

    execute {
        showForceUpdateNotificationFingerprint.method.returnEarly()
    }
}

private val showForceUpdateNotificationFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/applicationupdate/helper/AppUpdateNotificationHelperImpl;",
    name = "showForceUpdateNotification",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)
