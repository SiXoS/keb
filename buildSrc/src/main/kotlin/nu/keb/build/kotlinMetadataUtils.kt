package nu.keb.build

import org.objectweb.asm.tree.AnnotationNode
import org.objectweb.asm.tree.ClassNode
import java.lang.constant.ClassDesc
import kotlin.metadata.jvm.KotlinClassMetadata

fun AnnotationNode.refersToName(name: String) =
    desc.startsWith('L') && desc.endsWith(';') && desc.regionMatches(1, name, 0, name.length)

// Retrieves annotation values by key
private fun List<Any>.annotationValue(key: String): Any? {
    for (index in (0 until size / 2)) {
        if (this[index * 2] == key) {
            return this[index * 2 + 1]
        }
    }
    return null
}

// Defines a custom extension function to locate an annotation by its name in a ClassNode
fun ClassNode.findAnnotation(annotationName: String, includeInvisible: Boolean = false): AnnotationNode? {
    val visible = visibleAnnotations?.firstOrNull { it.refersToName(annotationName) }
    if (!includeInvisible) return visible
    return visible ?: invisibleAnnotations?.firstOrNull { it.refersToName(annotationName) }
}

// Operator to simplify retrieving annotation values
operator fun AnnotationNode.get(key: String): Any? = values.annotationValue(key)

// Extracts Kotlin metadata from a class node
fun ClassNode.readMetadataLenient(): KotlinClassMetadata? {
    val metadataAnnotation = findAnnotation("kotlin/Metadata", false) ?: return null
    @Suppress("UNCHECKED_CAST")
    val metadata = Metadata(
        kind = (metadataAnnotation["k"] as Int?) ?: 1,
        metadataVersion = (metadataAnnotation["mv"] as List<Int>?)?.toIntArray() ?: IntArray(0),
        data1 = (metadataAnnotation["d1"] as List<String>?)?.toTypedArray() ?: emptyArray(),
        data2 = (metadataAnnotation["d2"] as List<String>?)?.toTypedArray() ?: emptyArray(),
        extraString = (metadataAnnotation["xs"] as String?) ?: "",
        packageName = (metadataAnnotation["pn"] as String?) ?: "",
        extraInt = (metadataAnnotation["xi"] as Int?) ?: 0
    )
    return KotlinClassMetadata.readLenient(metadata)
}

 fun ClassDesc.isPrimitiveOrBoxed(): Boolean {
    return this.isPrimitive || this.isBoxed()
}

 fun ClassDesc.isBoxed(): Boolean =
    this.isClassOrInterface && this.packageName() == "java.lang" && boxedTypes.containsKey(this.displayName())

 val boxedTypes = mapOf(
    "String" to "String",
    "Boolean" to "boolean",
    "Integer" to "int",
    "Long" to "long",
    "Float" to "float",
    "Double" to "double",
    "Character" to "char",
    "Byte" to "byte",
    "Short" to "short",
)

 fun ClassDesc.typeName(): String {
    return if (isBoxed()) {
        boxedTypes[this.displayName()]!!
    } else if (isPrimitive) {
        displayName().uppercaseFirstChar()
    } else {
        displayName()
    }
}

 fun String.uppercaseFirstChar(): String {
    return this.substring(0, 1).uppercase() + this.substring(1)
}