package nu.keb.core.elements.parameters

import kotlin.math.min

class Transition(val parameterValue: ParameterValue<Double>, val target: Double, val seconds: Double) {

    var delta = target - parameterValue.value
    val start = parameterValue.value
    var elapsed = 0.0

    fun update(dt: Double): Boolean {
        elapsed = elapsed + dt/seconds
        parameterValue.value = start + delta * min(elapsed,1.0)
        return elapsed >= 1.0
    }

}