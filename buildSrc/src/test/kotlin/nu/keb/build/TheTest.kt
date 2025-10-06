package nu.keb.build

import org.approvaltests.Approvals
import org.approvaltests.core.Options
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import java.io.FileInputStream

open class TheTest {

    @Test
    fun test() {
        val input = File("build/classes/kotlin/test/nu/keb/build/testsources/User.class")
        println(input.absolutePath)
        val result = generateFrom(FileInputStream(input), "nu.keb.build.test")
        Approvals.verify(result, Options())
    }

}