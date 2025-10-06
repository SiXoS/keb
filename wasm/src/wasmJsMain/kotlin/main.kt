import nu.keb.core.ContentWrap
import nu.keb.core.decorations.Background
import nu.keb.core.decorations.Border
import nu.keb.core.elements.KElement
import nu.keb.core.elements.KHorizontalStack
import nu.keb.core.elements.KText
import nu.keb.core.elements.KVerticalStack
import nu.keb.core.startKeb


@OptIn(ExperimentalWasmJsInterop::class)
fun main() {

  startKeb(getApp())

}

fun getApp(): KElement {
  val stack = KVerticalStack {
    this.add(height = ContentWrap(), child = KHorizontalStack {
      this.decorate(Border(0.0, 0.0, 2.0, 0.0, "#CCC"))
      this.add(child = KText("keb"))
      this.add(width = ContentWrap(), child = KText("sök fält"))
    })
    this.add(child = KHorizontalStack {
      this.add(width = ContentWrap(), child = KVerticalStack {
        this.decorate(Border(0.0, 2.0, 0.0, 0.0, "#CCC"))
        this.add(height = ContentWrap(), child = KText("Meny grej 1 4") { this.pad(4.0) })
        this.add(height = ContentWrap(), child = KText("Meny grej 2") {
          this.decorate(Background("green"))
          this.pad(100.0, 100.0)
        })
        this.add(height = ContentWrap(), child = KText("Meny grej 3") { this.pad(4.0) })
        this.add(height = ContentWrap(), child = KText("Meny grej 4") { this.pad(4.0) })
      })
      this.add(child = KText("content") { decorate(Background("#DDD"))})
    })
  }
  return stack
}