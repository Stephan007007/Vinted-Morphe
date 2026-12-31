package app.template.patches.vinted.screenshots

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.registersUsed
import app.template.patches.shared.Constants.COMPATIBILITY_VINTED
import app.template.patches.vinted.misc.extension.sharedExtensionPatch

private const val EXTENSION_CLASS = "Lapp/template/extension/vinted/AllowScreenshotsPatch;"

@Suppress("unused")
val allowScreenshotsPatch = patch(
    name = "Allow screenshots",
    description = "Strips FLAG_SECURE from verified dialog window flag calls.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VINTED)
    dependsOn(sharedExtensionPatch)

    execute {
        listOf(
            n9dSetFlagsFingerprint,
            rc6SetFlagsFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.apply {
                findInstructionIndicesReversedOrThrow(
                    methodCall(smali = "Landroid/view/Window;->setFlags(II)V")
                ).forEach { index ->
                    val (windowReg, flagsReg, maskReg) = getInstruction(index).registersUsed
                    replaceInstruction(
                        index,
                        "invoke-static { v$windowReg, v$flagsReg, v$maskReg }, " +
                            "$EXTENSION_CLASS->setFlags(Landroid/view/Window;II)V"
                    )
                }
            }
        }
    }
}

private val n9dSetFlagsFingerprint = Fingerprint(
    definingClass = "Ln9d;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Lkotlin/jvm/functions/Function0;",
        "Lr9d;",
        "J",
        "Lhqb;"
    )
)

private val rc6SetFlagsFingerprint = Fingerprint(
    definingClass = "Lrc6;",
    name = "c",
    returnType = "V",
    parameters = listOf(
        "Lkotlin/jvm/functions/Function0;",
        "Loc6;",
        "Lhqb;",
        "Ll46;"
    )
)
