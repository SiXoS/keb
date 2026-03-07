package nu.keb.core.kontexts

interface MergableKontextual<T> {

    fun merge(higherPrioKontextual: T): T

}