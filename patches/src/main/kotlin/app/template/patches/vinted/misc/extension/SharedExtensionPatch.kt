package app.template.patches.vinted.misc.extension

import app.morphe.patches.all.misc.extension.activityOnCreateExtensionHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch

internal val sharedExtensionPatch = sharedExtensionPatch(
    "extension",
    activityOnCreateExtensionHook("/MDActivity;")
)
