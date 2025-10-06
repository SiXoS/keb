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
import java.lang.constant.ClassDesc

abstract class StateClassGeneration: DefaultTask() {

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


        for (file in classFiles) {

            /*val packageDir = File(outputDir, packageName(classNode.name))
            packageDir.mkdirs()
            val outFile = File(packageDir, "$baseName.kt")
            if (outFile.exists()) {
                outFile.delete()
            }
            outFile.createNewFile()
            outFile.writeText(output.toString())*/
        }

    }

    private fun kotlinType(type: ClassDesc): String {
        return if (type.isClassOrInterface) {
            val className = type.packageName() + "." + type.displayName()
            if (className.startsWith("Ljava.lang.")) {
                className.replace("Ljava.lang.", "")
            } else {
                className
            }
        } else if (type.isArray) {
            val innerType = kotlinType(type.arrayType())
            "$innerType[]"
        } else {
            type.displayName().substring(0, 1).uppercase() + type.displayName().substring(1)
        }
    }

    private fun baseName(qualifiedName: String): String {
        val lastIndexOfSlash = qualifiedName.lastIndexOf("/")
        return qualifiedName.substring(lastIndexOfSlash + 1)
    }

    private fun packageName(qualifiedName: String): String {
        val lastIndexOfDot = qualifiedName.lastIndexOf("/")
        return qualifiedName.substring(0, lastIndexOfDot)
    }
}