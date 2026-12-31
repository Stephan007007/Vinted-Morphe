package app.template.patches.vinted.filters

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VINTED
import app.template.patches.vinted.misc.extension.sharedExtensionPatch

private const val EXTENSION_CLASS = "Lapp/template/extension/vinted/SearchBrandBlacklistPatch;"

@Suppress("unused")
val searchBrandBlacklistPatch = patch(
    name = "Search brand blacklist",
    description = "Hides blacklisted brands from search filter pickers with an in-app manager (2-finger hold or app shortcut).",
    default = true
) {
    compatibleWith(COMPATIBILITY_VINTED)
    dependsOn(sharedExtensionPatch)

    execute {
        toFilteringOptionViewEntityFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->filterOptions(Ljava/util/List;)Ljava/util/List;
                move-result-object p0
            """
        )

        mdActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->onActivityCreate(Landroid/app/Activity;)V"
        )

        mdActivityOnNewIntentFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V"
        )

        mdActivityDispatchTouchEventFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS->onTouchEvent(Landroid/app/Activity;Landroid/view/MotionEvent;)V"
        )
    }
}

private val toFilteringOptionViewEntityFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/catalog/filters/dynamic/FilteringOptionViewEntityKt;",
    name = "toFilteringOptionViewEntity",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/util/List;")
)

private val mdActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/shell/MDActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

private val mdActivityOnNewIntentFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/shell/MDActivity;",
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;")
)

private val mdActivityDispatchTouchEventFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/shell/MDActivity;",
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;")
)
