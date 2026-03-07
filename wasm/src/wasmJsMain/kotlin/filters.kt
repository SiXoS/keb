import kotlinx.browser.window
import nu.keb.core.elements.Align
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.Space
import nu.keb.core.elements.StackModifiers
import nu.keb.core.elements.computational.kList
import nu.keb.core.elements.decorations.CursorType
import nu.keb.core.elements.kFlow
import nu.keb.core.elements.kImage
import nu.keb.core.elements.kRow
import nu.keb.core.elements.kStack
import nu.keb.core.elements.kText
import nu.keb.core.state.ReadableState
import nu.keb.core.state.SBoolean
import nu.keb.core.state.SL
import nu.keb.core.state.SM
import nu.keb.core.state.flatMap
import nu.keb.core.state.ifElse
import nu.keb.template.data.CountryFilterState
import nu.keb.template.data.CountryOptionState
import nu.keb.template.data.FilterState
import nu.keb.template.data.FiltersState
import nu.keb.template.data.LanguageFilterState
import nu.keb.template.data.LanguageOptionState

fun KNodeWithChildren<StackModifiers>.filterOptions(filterState: FilterState<*>) {
    when (filterState) {
        is CountryFilterState<*> -> countryOptions(filterState)
        is LanguageFilterState<*> -> languageOptions(filterState)
    }
}

fun KNodeWithChildren<StackModifiers>.countryOptions(countryFilter: CountryFilterState<*>) {
    val options = listOf("en", "fr", "ru", "zh", "uk", "sv")
    options.forEach { option ->
        val checked = countryFilter.options[option].flatMap { it?.checked ?: SBoolean(false) }
        this.filterOption(option, checked) {
            countryFilter.options[option] = CountryOptionState(SBoolean(!checked.getValue()))
        }
    }
}

fun KNodeWithChildren<StackModifiers>.languageOptions(languageFilter: LanguageFilterState<*>) {
    val options = listOf("en", "fr", "ru", "zh", "uk", "sv")

    options.forEach { option ->
        val checked = languageFilter.options[option].flatMap { it?.checked ?: SBoolean(false) }
        this.filterOption(option, checked) {
            if (languageFilter.options.containsKey(option).getValue()) {
                languageFilter.options[option].getValue()!!.checked.toggle()
            } else {
                languageFilter.options[option] = LanguageOptionState(SBoolean(true))
            }
        }
    }
}

fun KNodeWithChildren<StackModifiers>.filterOption(label: String, checked: ReadableState<Boolean>, onClick: () -> Unit) {
    this.kRow {
        this.name("row")
        this.pad(bottom = 3.0)
        this.kRow {
            this.onClick(onClick)
            this.name("opt")
            this.pad(5.0)
            this.border(1.0, "#aaa")
            this.cursor(CursorType.POINTER)
            this.whenHovering {
                this.background("#ddd")
            }

            this.kImage(imageSource = checked.ifElse("checkbox-check.svg", "checkbox-unchecked.svg")) {
                this.fillWidth(18.0)
                this.fillHeight(18.0)
            }
            this.kText(label)
        }
    }
}

fun FilterState<*>.name(): String = when (this) {
    is CountryFilterState<*> -> "Country"
    is LanguageFilterState<*> -> "Language"
}

@OptIn(ExperimentalWasmJsInterop::class)
fun <T> KNodeWithChildren<T>.filters() {
    val fs = FiltersState(
        SL(
            LanguageFilterState(SM("sv" to LanguageOptionState(SBoolean(true)), "en" to LanguageOptionState(SBoolean(true)))),
            CountryFilterState(SM("en" to CountryOptionState(SBoolean(true)), "ru" to CountryOptionState(SBoolean(true)))),
        )
    )
    window.setTimeout({
        (fs.filters[0].getValue() as LanguageFilterState<*>).options.put("uk", LanguageOptionState(SBoolean(true)))
        null
    }, 3000)
    this.kRow {
        this.background("#ccc")
        this.kStack {
            this.fillWidth(300.0)
            this.background("white")
            this.border(right = 1.0, color = "#aaa")
            this.kRow {
                this.background("yellow")
                this.name("parent")
                this.pad(5.0)
                this.wrapHeight()
                this.kFlow {
                    this.name("flow")
                    this.kText("o1")
                    this.kText(" o2")
                    this.kText(" text med massa text som kanske blir ett radbryte") {
                        this.font(size = 25.0)
                    }
                    this.kText(" o5")
                    this.kText("o6")
                    this.kText("o6")
                    this.kText("o6")
                    this.kText("o6")
                    this.kText("o6")
                    this.kText("o6")
                }
                this.kRow(modifiers = StackModifiers(align = Align.Center)) {
                    this.wrapWidth()
                    this.background("green")
                    this.borderRadius(100.0)
                    this.pad(5.0)
                    this.kText("13")
                }
            }
        }
        this.kRow(spacing = Space.Centre) {
            this.scrollable(true)
            this.kStack {
                this.fillWidth(700.0)
                this.wrapHeight()
                this.kList(list = fs.filters) { filter ->
                    this.kStack {
                        this.pad(top = 10.0)
                        this.kStack {
                            this.name("white")
                            this.background("white")
                            this.borderRadius(10.0)
                            this.pad(10.0)
                            this.kText(filter.name()) {
                                this.font(size = 24.0, weight = 600.0)
                                this.border(bottom = 1.0, color = "#aaa")
                            }
                            this.kStack {
                                this.name("filter box")
                                this.pad(top = 10.0)
                                this.filterOptions(filter)
                            }
                        }
                    }
                }
            }
        }

    }
}