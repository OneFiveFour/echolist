import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.jetbrains.kotlin.psi.KtClassBody
import org.jetbrains.kotlin.psi.KtDeclaration
import org.jetbrains.kotlin.psi.KtFunction
import org.jetbrains.kotlin.psi.KtFunctionType
import org.jetbrains.kotlin.psi.KtLambdaExpression
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtIfExpression
import org.jetbrains.kotlin.psi.KtIsExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtParenthesizedExpression
import org.jetbrains.kotlin.psi.KtPrefixExpression
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtQualifiedExpression
import org.jetbrains.kotlin.psi.KtTypeReference
import org.jetbrains.kotlin.psi.KtWhenExpression

private val predicateName = Regex("(is|are|has|have|had|can|could|should|would|must|may|was|were|will|did|does|do|needs|allows|supports|matches|contains|equals)[A-Z].*")
private val booleanOperators = setOf("==", "!=", "===", "!==", "<", ">", "<=", ">=", "in", "!in", "&&", "||")
private val booleanCalls = setOf(
    "all", "any", "none", "contains", "containsKey", "containsValue", "startsWith", "endsWith", "equals",
    "isEmpty", "isNotEmpty", "isBlank", "isNotBlank", "isNullOrEmpty", "isNullOrBlank", "matches",
    "contentEquals", "equalsIgnoreCase", "toBoolean", "toBooleanStrict", "toBooleanStrictOrNull",
    "getBoolean", "compareAndSet", "tryEmit", "tryLock"
)
private val booleanProperties = setOf("isSuccess", "isFailure")

internal class KotlinBooleanNames(files: Collection<KtFile>) {
    private val activeExpressions = mutableSetOf<KtExpression>()
    private val functions = files.flatMap { PsiTreeUtil.findChildrenOfType(it, KtNamedFunction::class.java) }
        .groupBy { it.name }

    private val propertyTypes = files.flatMap { file ->
        val declared = PsiTreeUtil.findChildrenOfType(file, KtProperty::class.java)
            .filter { !it.isLocal && it.typeReference != null }
            .map { it.name to it.typeReference }
        val constructorProperties = PsiTreeUtil.findChildrenOfType(file, KtParameter::class.java)
            .filter { it.hasValOrVar() && it.typeReference != null }
            .map { it.name to it.typeReference }
        declared + constructorProperties
    }.groupBy({ it.first }, { it.second })

    fun violations(file: KtFile): List<Pair<Int, String>> {
        val violations = mutableListOf<Pair<Int, String>>()
        for (property in PsiTreeUtil.findChildrenOfType(file, KtProperty::class.java)) {
            val name = property.name ?: continue
            if (predicateName.matches(name) || property.hasModifier(KtTokens.OVERRIDE_KEYWORD)) {
                continue
            }
            val isBoolean = when {
                property.typeReference != null -> property.typeReference.isBoolean()
                property.hasDelegate() -> predicate(property.delegateExpression, isState = true)
                else -> predicate(property.initializer ?: property.getter?.bodyExpression)
            }
            if (isBoolean) {
                violations += property.nameIdentifier!!.textOffset to name
            }
        }

        for (parameter in PsiTreeUtil.findChildrenOfType(file, KtParameter::class.java)) {
            val name = parameter.name ?: continue
            val owner = parameter.ownerFunction as? KtNamedFunction
            if (name == "_" || predicateName.matches(name) || parameter.hasModifier(KtTokens.OVERRIDE_KEYWORD) ||
                owner?.hasModifier(KtTokens.OVERRIDE_KEYWORD) == true
            ) {
                continue
            }
            val isBoolean = when {
                parameter.typeReference != null -> parameter.typeReference.isBoolean()
                else -> predicate(parameter.defaultValue) || isInferredBooleanParameter(parameter)
            }
            if (isBoolean) {
                violations += parameter.nameIdentifier!!.textOffset to name
            }
        }
        return violations
    }

    private fun isInferredBooleanParameter(parameter: KtParameter): Boolean {
        val lambda = PsiTreeUtil.getParentOfType(parameter, KtLambdaExpression::class.java) ?: return false
        val index = lambda.valueParameters.indexOf(parameter)
        if (index < 0) {
            return false
        }
        val annotatedType = (lambda.parent as? KtProperty)?.typeReference?.typeElement as? KtFunctionType
        if (annotatedType?.parameters?.getOrNull(index)?.typeReference.isBoolean()) {
            return true
        }

        val call = PsiTreeUtil.getParentOfType(lambda, KtCallExpression::class.java) ?: return false
        if (call.calleeExpression?.text !in setOf("checkAll", "forAll")) {
            return false
        }
        // Kotest supplies one value per generator, with an optional leading configuration argument.
        val generator = call.valueArguments.filter { it.getArgumentExpression() != lambda }
            .takeLast(lambda.valueParameters.size).getOrNull(index)?.getArgumentExpression()
        val qualified = generator as? KtQualifiedExpression ?: return false
        val generatorCall = qualified.selectorExpression as? KtCallExpression ?: return false
        return qualified.receiverExpression.text == "Arb" && generatorCall.calleeExpression?.text == "boolean"
    }

    private fun predicate(expression: KtExpression?, isState: Boolean = false): Boolean {
        if (expression == null || !activeExpressions.add(expression)) {
            return false
        }
        try {
            return inferPredicate(expression, isState)
        } finally {
            activeExpressions.remove(expression)
        }
    }

    private fun inferPredicate(expression: KtExpression, isState: Boolean): Boolean {
        return when (expression) {
            is KtParenthesizedExpression -> predicate(expression.expression, isState)
            is KtBlockExpression -> predicate(expression.statements.lastOrNull(), isState)
            is KtIfExpression -> predicate(expression.then, isState) && predicate(expression.`else`, isState)
            is KtWhenExpression -> expression.entries.isNotEmpty() &&
                expression.entries.all { predicate(it.expression, isState) }
            is KtQualifiedExpression -> {
                val call = expression.selectorExpression as? KtCallExpression
                when {
                    isState && call?.calleeExpression?.text in setOf("collectAsState", "collectAsStateWithLifecycle") ->
                        predicate(expression.receiverExpression, isState = true)
                    expression.receiverExpression.text == "this" -> predicate(expression.selectorExpression, isState)
                    expression.selectorExpression is KtNameReferenceExpression ->
                        hasBooleanPropertyType(expression.selectorExpression?.text, isState)
                    else -> predicate(expression.selectorExpression, isState)
                }
            }
            is KtCallExpression -> {
                val callee = expression.calleeExpression?.text
                val argument = expression.valueArguments.singleOrNull()?.getArgumentExpression()
                when {
                    callee in setOf("remember", "rememberSaveable") ->
                        predicate(expression.lambdaArguments.singleOrNull()?.getLambdaExpression()?.bodyExpression, isState)
                    isState && callee == "derivedStateOf" ->
                        predicate(expression.lambdaArguments.singleOrNull()?.getLambdaExpression()?.bodyExpression)
                    isState -> callee in setOf("mutableStateOf", "MutableStateFlow", "mutableStateOfBoolean") &&
                        (expression.typeArguments.singleOrNull()?.typeReference.isBoolean() || predicate(argument))
                    else -> callee in booleanCalls ||
                        functions[callee]?.all { function ->
                            when {
                                function.typeReference != null -> function.typeReference.isBoolean()
                                !function.hasBlockBody() -> predicate(function.bodyExpression)
                                else -> false
                            }
                        } == true
                }
            }
            is KtConstantExpression -> !isState && expression.text in setOf("true", "false")
            is KtBinaryExpression -> !isState && expression.operationReference.text in booleanOperators
            is KtPrefixExpression -> !isState && expression.operationToken == KtTokens.EXCL
            is KtIsExpression -> !isState
            is KtNameReferenceExpression -> inferReference(expression, isState)
            else -> false
        }
    }
    private fun hasBooleanPropertyType(name: String?, isState: Boolean): Boolean {
        return (!isState && name in booleanProperties) ||
            propertyTypes[name]?.all { it.isBoolean(isState) } == true
    }

    private fun inferReference(reference: KtNameReferenceExpression, isState: Boolean): Boolean {
        val name = reference.getReferencedName()
        val declaration = generateSequence(reference.parent) { it.parent }
            .flatMap { scope ->
                when (scope) {
                    is KtBlockExpression -> scope.statements.filterIsInstance<KtDeclaration>()
                        .filter { it.textOffset < reference.textOffset }.asReversed().asSequence()
                    is KtFunction -> scope.valueParameters.asSequence()
                    is KtClassBody -> scope.properties.asSequence()
                    is KtFile -> scope.declarations.asSequence()
                    else -> emptySequence()
                }
            }
            .filterIsInstance<KtNamedDeclaration>()
            .firstOrNull { it.name == name }
        return when (declaration) {
            is KtProperty -> when {
                declaration.typeReference != null -> declaration.typeReference.isBoolean(isState)
                declaration.hasDelegate() -> !isState && predicate(declaration.delegateExpression, isState = true)
                else -> predicate(declaration.initializer ?: declaration.getter?.bodyExpression, isState)
            }
            is KtParameter -> declaration.typeReference.isBoolean(isState) || predicate(declaration.defaultValue, isState)
            else -> false
        }
    }
}

private fun KtTypeReference?.isBoolean(isState: Boolean = false): Boolean {
    val type = this?.text?.removeSuffix("?") ?: return false
    return when {
        isState -> type.substringBefore("<").substringAfterLast('.') in
            setOf("State", "MutableState", "StateFlow", "MutableStateFlow") &&
            type.substringAfter("<").removeSuffix(">").removeSuffix("?") in setOf("Boolean", "kotlin.Boolean")
        else -> type in setOf("Boolean", "kotlin.Boolean")
    }
}
