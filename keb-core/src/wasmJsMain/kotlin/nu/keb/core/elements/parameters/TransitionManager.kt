package nu.keb.core.elements.parameters

class TransitionManager {
    val factories = ArrayList<TransitionFactory>()
    val activeTransitions = HashMap<Int, Transition>()

    fun add(definition: TransitionDefinition): TransitionFactory {
        val transitionFactory = TransitionFactory(definition) { parameterId, transition -> transitionCreated(parameterId, transition) }
        factories.add(transitionFactory)
        return transitionFactory
    }

    private fun transitionCreated(parameterId: Int, transition: Transition) {
        activeTransitions[parameterId] = transition
    }

    fun update(dt: Double) {
        val iterator = activeTransitions.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.value.update(dt)) {
                iterator.remove()
            }
        }
    }

}