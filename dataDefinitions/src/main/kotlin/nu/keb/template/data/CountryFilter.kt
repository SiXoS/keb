package nu.keb.template.data

data class CountryOption(var checked: Boolean)

data class CountryFilter(
    val options: Map<String, CountryOption>
): Filter()