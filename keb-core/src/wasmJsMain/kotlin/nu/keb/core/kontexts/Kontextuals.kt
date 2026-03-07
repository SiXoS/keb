package nu.keb.core

import kotlin.collections.HashMap
import kotlin.reflect.KClass

class Kontextuals {

    private val kontextuals = HashMap<KClass<*>, Any>()

    fun put(value: Any) {
        kontextuals.put(value::class, value)
    }

    fun <T : Any> get(clazz: KClass<T>): T? {
        @Suppress("UNCHECKED_CAST")
        return kontextuals[clazz] as T?
    }

}