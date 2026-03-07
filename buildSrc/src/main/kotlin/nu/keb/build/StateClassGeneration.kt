package nu.keb.build

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.SkipWhenEmpty
import org.gradle.api.tasks.TaskAction
import org.objectweb.asm.ClassReader
import org.objectweb.asm.tree.ClassNode
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.lang.constant.ClassDesc

abstract class StateClassGeneration : DefaultTask() {

    @get:InputFiles
    @get:SkipWhenEmpty
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @Input
    val buildToDirectory = "generated/sources/states"

    @Input
    var sourcePackageName: String? = null

    @OutputDirectory
    var outputDirectory: String = "build/$buildToDirectory"

    @TaskAction
    fun run() {
        val buildDir = project.layout.buildDirectory.asFile.get()
        val outputDir = File(buildDir, buildToDirectory)
        outputDir.mkdirs()

        val packageName = if (sourcePackageName.isNullOrBlank()) {
            throw IllegalArgumentException("sourcePackageName must be specified to the generate task.")
        } else {
            sourcePackageName!!
        }

        val packagePath = packageName.replace('.', File.separatorChar)
        val classFiles = sources.asFileTree.matching { it.include("**/$packagePath/**/*.class") }
            .files

        classFiles.forEach { classFile ->
            FileInputStream(classFile)
                .use { fis ->
                    val result = generateFrom(fis)
                    val outFile = File(outputDir, result.filePath)
                    outFile.parentFile.mkdirs()
                    FileOutputStream(outFile).use { fos ->
                        fos.writer(Charsets.UTF_8).use { it.write(result.content) } }
                }
        }

    }
}