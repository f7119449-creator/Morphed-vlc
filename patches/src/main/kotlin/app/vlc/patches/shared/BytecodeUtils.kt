package app.vlc.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

/**
 * The bytecode helpers the VLC patches share. A tiny subset of the util
 * package the official Morphe patches ship with, adapted to the APIs of
 * the morphe-patcher.
 */

/**
 * @return The registers of the method call at [index], in the
 * "{v0, v1, v2}" form an injected invoke takes over them.
 */
fun MutableMethod.invokeRegisters(index: Int): String {
    val instruction = getInstruction<Instruction>(index)
    if (instruction is RegisterRangeInstruction) {
        val start = instruction.startRegister
        val end = start + instruction.registerCount - 1
        return "v$start .. v$end"
    }
    return getInstruction<Instruction>(index).registersUsed.joinToString(", ") { "v$it" }
}

/**
 * @return The single register of the instruction at [index].
 */
fun MutableMethod.singleRegister(index: Int): Int =
    getInstruction<OneRegisterInstruction>(index).registerA

/**
 * @return The indexes of the instructions with the given opcode, in the
 * order they appear in the method.
 */
fun MutableMethod.indicesOf(opcode: Opcode): List<Int> =
    implementation?.instructions?.withIndex()
        ?.filter { it.value.opcode == opcode }
        ?.map { it.index }
        ?: throw PatchException("The method has no code to search")

/**
 * Throws unless the method has at least one instruction with the opcode.
 */
fun MutableMethod.requireOpcode(opcode: Opcode): List<Int> =
    indicesOf(opcode).ifEmpty { throw PatchException("No " + opcode.name + " instruction found") }
