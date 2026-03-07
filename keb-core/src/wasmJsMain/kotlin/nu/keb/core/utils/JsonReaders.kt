package nu.keb.core.utils

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

object JsonReaders {
    fun <T> getNullable(jsonElement: JsonElement?, path: List<String>, nonNullFetcher: (JsonElement?, List<String>) -> T): T? {
        return if (jsonElement == null || jsonElement is JsonNull) {
            null
        } else {
            nonNullFetcher(jsonElement, path)
        }
    }
    fun <T> getObject(jsonElement: JsonElement?, path: List<String>, objectCreator: (JsonObject, List<String>) -> T): T {
        return when (jsonElement) {
            is JsonObject -> objectCreator(jsonElement, path)
            else -> fail("object", jsonElement, path)
        }
    }

    fun getString(jsonElement: JsonElement?, path: List<String>): String {
        return when (jsonElement) {
            is JsonPrimitive -> jsonElement.content
            else -> fail("string", jsonElement, path)
        }
    }

    fun getInt(jsonElement: JsonElement?, path: List<String>): Int {
        return when (jsonElement) {
            is JsonPrimitive -> jsonElement.jsonPrimitive.intOrNull ?: fail("integer", jsonElement, path)
            else -> fail("integer", jsonElement, path)
        }
    }
    fun getLong(jsonElement: JsonElement?, path: List<String>): Long {
        return when (jsonElement) {
            is JsonPrimitive -> jsonElement.jsonPrimitive.longOrNull ?: fail("long", jsonElement, path)
            else -> fail("long", jsonElement, path)
        }
    }
    fun getDouble(jsonElement: JsonElement?, path: List<String>): Double {
        return when (jsonElement) {
            is JsonPrimitive -> jsonElement.jsonPrimitive.doubleOrNull ?: fail("double", jsonElement, path)
            else -> fail("double", jsonElement, path)
        }
    }
    fun getFloat(jsonElement: JsonElement?, path: List<String>): Float {
        return when (jsonElement) {
            is JsonPrimitive -> jsonElement.jsonPrimitive.floatOrNull ?: fail("float", jsonElement, path)
            else -> fail("float", jsonElement, path)
        }
    }
    fun getBoolean(jsonElement: JsonElement?, path: List<String>): Boolean {
        return when (jsonElement) {
            is JsonPrimitive -> jsonElement.jsonPrimitive.booleanOrNull ?: fail("boolean", jsonElement, path)
            else -> fail("boolean", jsonElement, path)
        }
    }
    fun <T> getList(jsonElement: JsonElement?, path: List<String>, itemReader: (json: JsonElement, path: List<String>) -> T): List<T> {
        return when (jsonElement) {
            is JsonArray -> jsonElement.mapIndexed { i, subItem -> itemReader(subItem, path.plus(i.toString())) }
            else -> fail("array", jsonElement, path)
        }
    }
    fun <K,V> getMap(jsonElement: JsonElement?, path: List<String>, keyReader: (json: JsonElement, path: List<String>) -> K, valueReader: (json: JsonElement, path: List<String>) -> V): Map<K,V> {
        return when (jsonElement) {
            is JsonObject -> jsonElement.entries.associate { (keyJson, valueJson) ->
                keyReader.invoke(
                    JsonPrimitive(
                        keyJson
                    ), path.plus(keyJson)
                ) to valueReader.invoke(valueJson, path.plus(keyJson))
            }
            else -> fail("map (as an object)", jsonElement, path)
        }
    }

    private fun fail(
        expectedType: String,
        jsonElement: JsonElement?,
        path: List<String>,
    ): Nothing {
        val actual = if (jsonElement == null) {
            "null"
        } else if (jsonElement is JsonPrimitive) {
            jsonElement.content
        } else {
            jsonElement::class.simpleName
        }
        error("Expected '$expectedType', received '${actual}' at ${path.joinToString(".")}")
    }
}
