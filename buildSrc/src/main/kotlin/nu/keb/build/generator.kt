package nu.keb.build

import org.objectweb.asm.ClassReader
import org.objectweb.asm.tree.ClassNode
import java.io.File
import java.io.InputStream
import java.lang.constant.ClassDesc

fun generateFrom(file: InputStream, packageName: String): String {
    val classNode = file.toClassNode()
    if (classNode.superName != "java/lang/Object") {
        throw IllegalArgumentException("Does not support objects with inheritance")
    }
    val output = StringBuilder("package $packageName\n\n")
    output.append("import nu.keb.core.state.SString\n\n")
    output.append("import nu.keb.core.utils.Cloneable\n\n")
    val baseName = baseName(classNode.name)
    output.append("class ${baseName}State(")

    val fields = mutableListOf<String>()
    classNode.fields.forEach { field ->
        println("desc: " + String::class.java.descriptorString())
        val type = ClassDesc.ofInternalName(field.desc.replace(";", ""))
        val kotlinType = kotlinType(type)
        output.append("val ${field.name}: SString, ")
        fields.add(field.name)
    }

    output.appendLine("): Cloneable<${baseName}State> {")

    output.appendLine("  fun clone(): ${baseName}State {")
    output.appendLine("    return ${baseName}State(")
    fields.forEach { field ->
        output.appendLine("      ${field}.clone(),")
    }
    output.appendLine("    )")
    output.appendLine("  }")

    output.appendLine("  fun updateFrom(source: ${baseName}State) {")
    fields.forEach { field ->
        output.appendLine("    ${field}.updateFrom(source.$field)")
    }
    output.appendLine("  }")


    output.appendLine("  companion object {")
    output.appendLine("    fun fromJson(json: JsonElement): ${baseName}State {")
    output.appendLine("      val jsonObject = json.jsonObject")
    output.appendLine("      return ${baseName}State(")
    fields.forEach { field ->
        output.appendLine("        jsonObject.get(\"$field\")!!.jsonPrimitive.content,")

    }
    output.appendLine("      )")
    output.appendLine("    }")
    output.appendLine("  }")

    output.appendLine("}")
    return output.toString()
}

private fun kotlinType(type: ClassDesc): String {
    return if (type.isClassOrInterface) {
        val className = type.packageName() + "." + type.displayName()
        if (className.startsWith("Ljava.lang.")) {
            className.replace("Ljava.lang.", "")
        } else {
            className
        }
    } else if (type.isArray) {
        val innerType = kotlinType(type.arrayType())
        "$innerType[]"
    } else {
        type.displayName().substring(0, 1).uppercase() + type.displayName().substring(1)
    }
}

private fun baseName(qualifiedName: String): String {
    val lastIndexOfSlash = qualifiedName.lastIndexOf("/")
    return qualifiedName.substring(lastIndexOfSlash + 1)
}

fun InputStream.toClassNode(): ClassNode {
    val node = ClassNode()
    this.use { ClassReader(it).accept(node, ClassReader.SKIP_CODE) }
    return node
}