package nu.keb.core.elements.parameters

class TransitionFactory(val definition: TransitionDefinition, val onCreated: (parameterId: Int, transition: Transition) -> Unit) {

    fun create(parameter: ParameterValue<Double>, target: Double): Transition {
        val transition = Transition(parameter, target, definition.seconds)
        onCreated(parameter.id, transition)
        return transition
    }

}