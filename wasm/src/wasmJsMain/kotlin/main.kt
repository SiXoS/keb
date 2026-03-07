import kotlinx.browser.document
import kotlinx.browser.window
import nu.keb.core.elements.Align
import nu.keb.core.elements.FunctionKElement
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.Space
import nu.keb.core.elements.StackModifiers
import nu.keb.core.elements.computational.KRouteNode
import nu.keb.core.elements.computational.PathRoute
import nu.keb.core.elements.computational.kRoute
import nu.keb.core.elements.kBox
import nu.keb.core.elements.kRow
import nu.keb.core.elements.kText
import nu.keb.core.elements.kStack
import nu.keb.core.startKeb
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.Worker

@OptIn(ExperimentalWasmJsInterop::class)
fun main() {

  startKeb {
    this.kRoute {
      this.login(PathRoute("login"))
      this.frame()
    }
  }
}

fun <T> KNodeWithChildren<T>.frame() {
  this.kStack {
    this.kRow(spacing = Space.Centre) {
      this.wrapHeight()
      this.pad(8.0)
      this.background("#cc3381")
      this.kRow {
        this.fillWidth(900.0)
        this.kText("Keb") {
          this.font(size = 32.0, weight = 600.0, color = "#fff")
        }
      }
    }
    this.kBox {
      this.fillHeight(1.0)
      this.background("#ccc")
    }
    this.filters()
  }
}