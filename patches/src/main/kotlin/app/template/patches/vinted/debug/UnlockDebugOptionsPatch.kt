package app.template.patches.vinted.debug

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VINTED
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockDebugOptionsPatch = patch(
    name = "Unlock developer options",
    description = "Enables the hidden debug menu and 4-tap gesture without flipping BuildContext.DEBUG globally.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VINTED)

    execute {
        godWasHereFingerprint.method.returnEarly(true)

        mdActivityDispatchTouchEventFingerprint.method.apply {
            val index = findInstructionIndicesReversedOrThrow(
                fieldAccess(
                    opcode = Opcode.IGET_BOOLEAN,
                    definingClass = "Lcom/vinted/core/buildcontext/BuildContext;",
                    name = "DEBUG",
                    type = "Z"
                )
            ).single()

            val targetRegister = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const/4 v$targetRegister, 0x1")
        }
    }
}

private val godWasHereFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/installation/Installation;",
    name = "godWasHere",
    returnType = "Z",
    parameters = listOf()
)

private val mdActivityDispatchTouchEventFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/shell/MDActivity;",
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;")
)
