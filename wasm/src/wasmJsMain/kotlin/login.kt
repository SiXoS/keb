import nu.keb.core.elements.Align
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.LeftMouseButton
import nu.keb.core.elements.MouseButtonType
import nu.keb.core.elements.Space
import nu.keb.core.elements.StackModifiers
import nu.keb.core.elements.decorations.CursorType
import nu.keb.core.elements.forms.kInput
import nu.keb.core.elements.kBox
import nu.keb.core.elements.kRow
import nu.keb.core.elements.kOverlayed
import nu.keb.core.elements.kText
import nu.keb.core.elements.kStack
import nu.keb.core.elements.parameters.TransitionDefinition
import nu.keb.core.elements.parameters.TransitionParameter
import nu.keb.core.state.SBoolean
import nu.keb.core.state.SString
import nu.keb.core.state.map
import nu.keb.core.state.states


fun <T> KNodeWithChildren<T>.login(modifiers: T) {
    kRow(modifiers = modifiers, Space.Centre) {
        font(size = 16.0, weight = 400.0)
        background("#ccc")
        kStack(modifiers = StackModifiers(align = Align.Center)) {
            fillWidth(300.0)
            background("#fff")
            borderRadius(10.0)
            dropShadow(20.0, "#999")
            kText("Meny grej 1 4") {
                font(size = 24.0, weight = 700.0)
                pad(10.0, 10.0)
            }
            kBox {
                fillHeight(1.0)
                background("#ccc")
            }
            loginForm()
        }
    }

}

private fun <T> KNodeWithChildren<T>.loginForm(modifiers: T? = null) {
    val userName = SString("")
    val password = SString("")
    return kStack(modifiers = modifiers) {
        wrapHeight()
        kStack {
            pad(10.0)
            inputField(userName)
            inputField(password)
        }
        kBox {
            fillHeight(1.0)
            background("#ccc")
        }
        kRow(spacing = Space.End) {
            pad(5.0)
            kText("Log in") {
                pad(5.0)
                background("#ccc")
                cursor(CursorType.POINTER)
                whenHovering {
                    dropShadow(5.0, "#bbb")
                }
                onMouseButton { event ->
                    println("event: ${event.button::class.simpleName}, type: ${event.type.name}")
                    if (event.type == MouseButtonType.CLICK && event.button is LeftMouseButton) {
                        kontext.navigate("/admin")
                    }
                }
            }
        }
    }
}

private fun <T> KNodeWithChildren<T>.inputField(inputText: SString, modifiers: T? = null) {
    var inputHover = SBoolean(false)
    kOverlayed(modifiers) {
        wrapHeight()
        kStack {
            pad(top = 4.0)
            kInput(inputText) {
                hoverState().listen { inputHover.value = it }
                pad(4.0, 4.0, 4.0, 4.0)
                borderRadius(5.0)
                border(2.0, 2.0, 2.0, 2.0, "#AAA")
                whenHovering {
                    border(3.0, 3.0, 3.0, 3.0, null)
                    insetShadow(blurAmount = 5.0)
                    cursor(CursorType.TEXT)
                }
            }
        }
        kRow {
            ignoreMouseEvents = true
            pad(left = 5.0)
            wrapWidth()
            kText("Label", StackModifiers(align = Align.Start)) {
                transition(
                    TransitionDefinition(0.1), TransitionParameter.PADDING_LEFT, TransitionParameter.PADDING_TOP,
                    TransitionParameter.FONT_SIZE
                )
                background("#fff")
                states(inputHover, inputText.map { it.isNotEmpty() }) { hovering, hasText ->
                    if (hovering || hasText) {
                        font(size = 10.0, weight = 300.0)
                        pad(verticalPadding = 0.0, horizontalPadding = 5.0)
                    } else {
                        font(size = 16.0, weight = 300.0)
                        pad(9.0, 5.0, 5.0, 0.0)
                    }
                }
            }
        }
    }
}