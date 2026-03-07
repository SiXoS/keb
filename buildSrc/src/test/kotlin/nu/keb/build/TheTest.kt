package nu.keb.build

import nu.keb.build.testsources.User
import org.approvaltests.Approvals
import org.approvaltests.core.Options
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import java.io.FileInputStream
import java.lang.constant.ClassDesc

open class TheTest {

    @Test
    fun test() {
        val input = File("build/classes/kotlin/test/nu/keb/build/testsources/User.class")
        val result = generateFrom(FileInputStream(input))
        assertThat(result.filePath).isEqualTo("nu/keb/build/testsources/User.kt")
        Approvals.verify(result.content, Options())
    }

    @Test
    fun testUsers() {
        val input = File("build/classes/kotlin/test/nu/keb/build/testsources/Users.class")
        val result = generateFrom(FileInputStream(input))
        assertThat(result.filePath).isEqualTo("nu/keb/build/testsources/Users.kt")
        Approvals.verify(result.content, Options())
    }

    @Test
    fun testInheritance() {
        val input = File("build/classes/kotlin/test/nu/keb/build/testsources/inheritance/Vehicle.class")
        val result = generateFrom(FileInputStream(input))
        assertThat(result.filePath).isEqualTo("nu/keb/build/testsources/inheritance/Vehicle.kt")
        Approvals.verify(result.content, Options())
    }

    @Test
    fun testInheritance2() {
        val inputBike = File("build/classes/kotlin/test/nu/keb/build/testsources/inheritance/Bike.class")
        val resultBike = generateFrom(FileInputStream(inputBike))
        assertThat(resultBike.filePath).isEqualTo("nu/keb/build/testsources/inheritance/Bike.kt")
        Approvals.verify(resultBike.content, Options())
    }

}