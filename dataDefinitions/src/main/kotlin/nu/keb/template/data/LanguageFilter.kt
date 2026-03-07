package nu.keb.template.data

data class LanguageOption(var checked: Boolean)

data class LanguageFilter(
    val options: Map<String, LanguageOption>
): Filter()
