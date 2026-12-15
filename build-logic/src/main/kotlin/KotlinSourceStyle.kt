import java.io.File
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.workers.WorkAction
import org.gradle.workers.WorkParameters
import org.jetbrains.kotlin.K1Deprecation
import org.jetbrains.kotlin.cli.jvm.compiler.EnvironmentConfigFiles
import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCoreEnvironment
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtDeclaration
import org.jetbrains.kotlin.psi.KtIfExpression
import org.jetbrains.kotlin.psi.KtPsiFactory
import org.jetbrains.kotlin.psi.KtWhenEntry

abstract class CheckKotlinSourceStyle : WorkAction<CheckKotlinSourceStyle.Parameters> {
    interface Parameters : WorkParameters {
        val repository: DirectoryProperty
        val sources: ConfigurableFileCollection
    }

    override fun execute() {
        val violations = findKotlinStyleViolations(parameters.repository.get().asFile, parameters.sources.files)
        if (violations.isNotEmpty()) {
            throw GradleException(violations.joinToString("\n"))
        }
    }
}

@OptIn(K1Deprecation::class, CompilerConfiguration.Internals::class)
private fun findKotlinStyleViolations(repository: File, sources: Set<File>): List<String> {
    val disposable = Disposer.newDisposable()
    try {
        val environment = KotlinCoreEnvironment.createForProduction(
            disposable,
            CompilerConfiguration(),
            EnvironmentConfigFiles.JVM_CONFIG_FILES
        )
        val factory = KtPsiFactory(environment.project, false)
        val violations = mutableListOf<String>()
        val parsedSources = sources.sortedBy { it.path }.associateWith { factory.createFile(it.name, it.readText()) }
        val booleanNames = KotlinBooleanNames(parsedSources.values)
        for ((file, kotlinFile) in parsedSources) {
            val path = file.relativeTo(repository).invariantSeparatorsPath
            val source = kotlinFile.text
            for (expression in PsiTreeUtil.findChildrenOfType(kotlinFile, KtIfExpression::class.java)) {
                val branch = expression.then as? KtBlockExpression
                val message = when {
                    expression.elseKeyword != null -> "Use when for a conditional with else or else if."
                    branch == null || !branch.hasMultilineBody() -> "Put the if body in a multiline block with braces."
                    else -> continue
                }
                val lineNumber = source.take(expression.textOffset).count { it == '\n' } + 1
                violations += "$path:$lineNumber: $message"
            }
            for (entry in PsiTreeUtil.findChildrenOfType(kotlinFile, KtWhenEntry::class.java)) {
                val branch = entry.expression as? KtBlockExpression ?: continue
                val statement = branch.statements.singleOrNull() ?: continue
                if (statement is KtDeclaration || '\n' in statement.text ||
                    branch.text.removePrefix("{").removeSuffix("}").trim() != statement.text
                ) {
                    continue
                }
                val lineNumber = source.take(entry.textOffset).count { it == '\n' } + 1
                violations += "$path:$lineNumber: Write a single-line when branch directly after -> without braces."
            }
            for ((offset, name) in booleanNames.violations(kotlinFile)) {
                val lineNumber = source.take(offset).count { it == '\n' } + 1
                violations += "$path:$lineNumber: Boolean '$name' needs a predicate prefix such as is, has, can, or should."
            }
        }
        return violations
    } finally {
        Disposer.dispose(disposable)
    }
}

private fun KtBlockExpression.hasMultilineBody(): Boolean {
    val body = text.removePrefix("{").removeSuffix("}")
    if (body.isBlank()) {
        return '\n' in body
    }

    return '\n' in body.takeWhile { it.isWhitespace() } &&
        '\n' in body.takeLastWhile { it.isWhitespace() }
}
