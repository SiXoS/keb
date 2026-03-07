package nu.keb.build

import org.objectweb.asm.ClassReader
import org.objectweb.asm.tree.ClassNode
import java.io.InputStream
import java.lang.constant.ClassDesc
import kotlin.collections.mutableSetOf
import kotlin.metadata.KmClassifier
import kotlin.metadata.KmType
import kotlin.metadata.isNullable
import kotlin.metadata.isVar
import kotlin.metadata.jvm.KotlinClassMetadata

data class GenerationResult(
    val filePath: String,
    val content: String,
)

data class InheritanceInfo(
    val parent: String,
)

fun generateFrom(file: InputStream): GenerationResult {
    val classNode = file.toClassNode()
    val kotlinData = classNode.readMetadataLenient()
    val kotlinClass: KotlinClassMetadata.Class? = when (kotlinData) {
        is KotlinClassMetadata.Class -> kotlinData
        else -> null
    }
    val inheritanceInfo = if (classNode.superName != "java/lang/Object") {
        InheritanceInfo(classNode.superName.replace("/", "."))
    } else {
        null
    }
    val packagePath = packagePath(classNode.name)
    val output = StringBuilder("package ${packagePath.replace("/", ".")}\n\n")
    output.append("import nu.keb.core.state.*\n")
    output.append("import nu.keb.core.utils.JsonReaders\n")
    output.append("import nu.keb.core.utils.Cloneable\n\n")
    output.append("import kotlinx.serialization.json.*\n\n")
    val baseName = baseName(classNode.name)
    val isSealed = kotlinClass?.kmClass?.sealedSubclasses?.isNotEmpty()
    if (isSealed == true) {
        output.append("sealed ")
    }
    output.appendLine("class ${baseName}State<SELF: ${baseName}State<SELF>>(")

    val parameters = mutableListOf<KParam>()
    kotlinClass?.kmClass?.constructors?.firstOrNull()?.valueParameters?.forEach { param ->
        val isOptional = param.type.isNullable
        val kotlinProps = kotlinClass.kmClass.properties.find { it.name == param.name }
        val kParam = KParam(
            param.name,
            KType.fromField(param.type, isOptional, param.name, kotlinProps),
            kotlinProps != null
        )
        parameters.add(kParam)
    }
    parameters.forEach {
        output.append("  ")
        if (it.isField) {
            output.append("val ")
        }
        output.append("${it.name}: ")
        if (it.type.isPrimitiveVal) {
            output.append(it.type.plainType)
        } else {
            output.append(it.type.stateAnalog)
        }
        output.appendLine(",")
    }
    output.append("): ")
    if (inheritanceInfo != null) {
        output.append("${inheritanceInfo.parent}State<SELF>(")
        output.append(parameters.filter { !it.isField }.joinToString(", ") { it.name })
        output.append("), ")
    }
    output.appendLine("Cloneable<SELF> {")

    if (isSealed != true) {
        output.appendLine("  override fun clone(): SELF {")
        output.appendLine("    return ${baseName}State(")
        parameters.forEach { param ->
            if (param.type.isPrimitiveVal) {
                output.appendLine("      ${param.name},")
            } else {
                output.appendLine("      ${param.name}.clone(),")
            }
        }
        output.appendLine("    ) as SELF")
        output.appendLine("  }")
    }

    if (inheritanceInfo != null) {
        output.appendLine("  override fun updateFrom(source: SELF) {")
        output.appendLine("    super.updateFrom(source)")
    } else {
        output.appendLine("  open fun updateFrom(source: SELF) {")
    }
    parameters.filter { it.isField }.forEach { field ->
        if (field.type.isPrimitiveVal) {
            // TODO can't change val. Should we verify that they are the same?
        } else {
            output.appendLine("    ${field.name}.updateFrom(source.${field.name})")
        }
    }
    output.appendLine("  }")

    output.appendLine("  companion object {")
    output.appendLine("    fun fromJson(json: JsonObject, path: List<String>): ${baseName}State<*> {")

    if (isSealed == true) {
        output.appendLine("      val clazz = JsonReaders.getString(json.get(\"clazz\"), path.plus(\"clazz\"))")
        output.appendLine("      return when (clazz) {")
        kotlinClass.kmClass.sealedSubclasses.forEach { subClass ->
            val subClassName = subClass.replace("/", ".")
            output.appendLine("        \"$subClassName\" -> ${subClassName}State.fromJson(json, path)")
        }
        output.appendLine("        else -> error(\"Unknown subclass '\$clazz' when reading '${baseName}State' at \${path.joinToString(\".\")}\")")
        output.appendLine("      }")
    } else {
        output.appendLine("      return ${baseName}State(")
        parameters.forEach { field ->
            output.appendLine("        ${field.type.jsonReader.toMethod()},")
        }
        output.appendLine("      )")
    }
    output.appendLine("    }")
    output.appendLine("  }")

    output.appendLine("}")
    return GenerationResult(classNode.name + ".kt", output.toString())
}

private fun baseName(qualifiedName: String): String {
    val lastIndexOfSlash = qualifiedName.lastIndexOf("/")
    return qualifiedName.substring(lastIndexOfSlash + 1)
}

private fun packagePath(qualifiedName: String): String {
    val lastIndexOfSlash = qualifiedName.lastIndexOf("/")
    return qualifiedName.substring(0, lastIndexOfSlash)
}

fun InputStream.toClassNode(): ClassNode {
    val node = ClassNode()
    this.use { ClassReader(it).accept(node, ClassReader.SKIP_CODE) }
    return node
}