package nu.keb.build

import kotlin.metadata.KmClassifier
import kotlin.metadata.KmProperty
import kotlin.metadata.KmType
import kotlin.metadata.isVar

class KParam(
    val name: String,
    val type: KType,
    val isField: Boolean,
)

val primitives: List<String> = listOf(
    "kotlin/Byte",
    "kotlin/Short",
    "kotlin/Int",
    "kotlin/Long",
    "kotlin/Float",
    "kotlin/Double",
    "kotlin/String",
    "kotlin/Boolean",
    "kotlin/Char",
)

fun KmType.isPrimitive(): Boolean {
    return primitives.contains((classifier as KmClassifier.Class).name)
}

fun KmType.displayName(): String {
    return if (isPrimitive()) {
        (classifier as KmClassifier.Class).name.replace("kotlin/", "")
    } else {
        (classifier as KmClassifier.Class).name.replace("/", ".")
    }
}

class KType(
    val stateAnalog: String,
    val jsonReader: DataReaderFunction,
    val plainType: String,
    val isPrimitiveVal: Boolean,
) {

    companion object {
        fun fromField(
            type: KmType, isOptional: Boolean, fieldName: String?, kotlinProp: KmProperty?,
        ): KType {
            return if (type.isPrimitive()) {
                val capitalizedName = type.displayName()
                val baseMethod = "get$capitalizedName"
                val stateAnalog = "S" + (if (isOptional) "O" else "") + capitalizedName
                val isPrimitiveVal = kotlinProp == null || !kotlinProp.isVar
                val stateWrapper = if (isPrimitiveVal) {
                    null
                } else {
                    stateAnalog
                }
                KType(
                    stateAnalog,
                    dataReaderFunction(
                        baseMethod,
                        stateWrapper,
                        fieldName,
                        isOptional,
                        emptyList<String>()
                    ),
                    capitalizedName,
                    isPrimitiveVal,
                )
            } else if (type.displayName() == "kotlin.collections.List") {
                val typeArg = type.arguments[0]
                val typeArgKType = fromField(typeArg.type!!, false, null, null)
                val stateAnalog =
                    "SL<${typeArgKType.plainType}>"
                KType(
                    stateAnalog,
                    dataReaderFunction(
                        "getList",
                        stateAnalog,
                        fieldName,
                        isOptional,
                        listOf("{ json, path -> ${typeArgKType.jsonReader.copy(stateWrapper = null).toMethod()} }")
                    ),
                    stateAnalog,
                    false,
                )
            } else if (type.displayName() == "kotlin.collections.Map") {
                val typeArgKeyType = fromField(type.arguments[0].type!!, false, null, null)
                val typeArgValueType = fromField(type.arguments[1].type!!, false, null, null)
                val stateAnalog =
                    "SM<${typeArgKeyType.plainType}, ${typeArgValueType.plainType}>"
                KType(
                    stateAnalog,
                    dataReaderFunction(
                        "getMap",
                        stateAnalog,
                        fieldName,
                        isOptional,
                        listOf(
                            "{ json, path -> ${typeArgKeyType.jsonReader.copy(stateWrapper = null).toMethod()} }",
                            "{ json, path -> ${typeArgValueType.jsonReader.copy(stateWrapper = null).toMethod()} }",
                        )
                    ),
                    stateAnalog,
                    false,
                )
            } else {
                val qualifiedObjectName = type.displayName() + "State"
                KType(
                    qualifiedObjectName,
                    dataReaderFunction(
                        "getObject",
                        null,
                        fieldName,
                        isOptional,
                        listOf("{ json, path -> $qualifiedObjectName.fromJson(json, path) }")
                    ),
                    "$qualifiedObjectName<*>",
                    false,
                )
            }
        }

        fun dataReaderFunction(
            functionName: String,
            stateWrapper: String?,
            fieldName: String?,
            isOptional: Boolean,
            extraArguments: List<String>,
        ): DataReaderFunction {
            return if (isOptional) {
                val actualReaderFunction = DataReaderFunction(functionName, null, emptyList(), null)
                DataReaderFunction(
                    "getNullable",
                    fieldName,
                    listOf("{ json, path -> ${actualReaderFunction.toMethod()} }"),
                    null
                )
            } else {
                DataReaderFunction(functionName, fieldName, extraArguments, stateWrapper)
            }
        }
    }

}

data class DataReaderFunction(
    val functionName: String,
    val fieldName: String?,
    val extraArguments: List<String>,
    val stateWrapper: String?,
) {
    fun toMethod(): String {
        var jsonValueReader = "JsonReaders." +
                functionName +
                "(" +
                (fieldName?.let { "json.get(\"$it\"), " } ?: "json, ") +
                (fieldName?.let { "path.plus(\"$it\"), " } ?: "path, ") +
                extraArguments.joinToString(",") +
                ")"
        if (stateWrapper != null) {
            jsonValueReader = "$stateWrapper($jsonValueReader)"
        }
        return jsonValueReader
    }
}
