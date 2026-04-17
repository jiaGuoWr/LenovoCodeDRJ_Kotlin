package com.lenovo.drj.kotlin.inspections.naming

import com.intellij.codeInspection.ProblemsHolder
import com.lenovo.drj.kotlin.framework.annotation.DrjRule
import com.lenovo.drj.kotlin.framework.annotation.Severity
import com.lenovo.drj.kotlin.inspections.AbstractDrjInspection
import com.lenovo.drj.kotlin.inspections.RuleCategory
import com.lenovo.drj.kotlin.quickfixes.RenameQuickFix
import com.lenovo.drj.kotlin.utils.InspectionBundle
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.*

/**
 * KT-NAME001: Enforces Kotlin naming conventions.
 *
 * Kotlin naming conventions:
 * - Classes, interfaces, objects: PascalCase
 * - Functions, properties, local variables: camelCase
 * - Constants (const val): SCREAMING_SNAKE_CASE
 * - Packages: lowercase, no underscores
 */
@DrjRule(
    id = "KT-NAME001",
    category = RuleCategory.NAMING,
    severity = Severity.WARNING,
    enabledByDefault = true,
    descriptionKey = "inspection.name001.description",
    tags = ["naming", "convention", "style", "clean-code"],
    badExample = """
        class user_service { }           // Should be: UserService
        fun GetUserData() { }            // Should be: getUserData
        const val maxSize = 100          // Should be: MAX_SIZE
    """,
    goodExample = """
        class UserService { }
        fun getUserData() { }
        const val MAX_SIZE = 100
    """
)
class NamingConventionInspection : AbstractDrjInspection() {

    override fun createVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): KtVisitorVoid {
        val strictMode = runtimeContext(holder).globalSettings.strictNamingConvention
        return object : KtVisitorVoid() {
            override fun visitClass(klass: KtClass) {
                super.visitClass(klass)
                checkClassName(klass, holder, strictMode)
            }
            
            override fun visitObjectDeclaration(declaration: KtObjectDeclaration) {
                super.visitObjectDeclaration(declaration)
                checkObjectName(declaration, holder)
            }
            
            override fun visitNamedFunction(function: KtNamedFunction) {
                super.visitNamedFunction(function)
                checkFunctionName(function, holder, strictMode)
            }
            
            override fun visitProperty(property: KtProperty) {
                super.visitProperty(property)
                checkPropertyName(property, holder, strictMode)
            }
            
            override fun visitPackageDirective(directive: KtPackageDirective) {
                super.visitPackageDirective(directive)
                checkPackageName(directive, holder)
            }
        }
    }
    
    private fun checkClassName(klass: KtClass, holder: ProblemsHolder, strictMode: Boolean) {
        val name = klass.name ?: return
        val nameIdentifier = klass.nameIdentifier ?: return
        
        if (!shouldInspectByVisibility(klass, strictMode)) return
        
        if (klass.isInterface()) {
            if (!isPascalCase(name)) {
                holder.registerProblem(
                    nameIdentifier,
                    prefixedMessage(InspectionBundle.message("inspection.name001.message", name, "PascalCase")),
                    RenameQuickFix(toPascalCase(name))
                )
            }
        } else {
            if (!isPascalCase(name)) {
                holder.registerProblem(
                    nameIdentifier,
                    prefixedMessage(InspectionBundle.message("inspection.name001.message", name, "PascalCase")),
                    RenameQuickFix(toPascalCase(name))
                )
            }
        }
    }
    
    private fun checkObjectName(declaration: KtObjectDeclaration, holder: ProblemsHolder) {
        val name = declaration.name ?: return
        val nameIdentifier = declaration.nameIdentifier ?: return
        
        if (declaration.isCompanion()) return
        
        if (!isPascalCase(name)) {
            holder.registerProblem(
                nameIdentifier,
                prefixedMessage(InspectionBundle.message("inspection.name001.message", name, "PascalCase")),
                RenameQuickFix(toPascalCase(name))
            )
        }
    }
    
    private fun checkFunctionName(function: KtNamedFunction, holder: ProblemsHolder, strictMode: Boolean) {
        val name = function.name ?: return
        val nameIdentifier = function.nameIdentifier ?: return
        
        if (!shouldInspectByVisibility(function, strictMode)) return
        
        if (isTestFunction(function)) return
        
        if (!isCamelCase(name)) {
            holder.registerProblem(
                nameIdentifier,
                prefixedMessage(InspectionBundle.message("inspection.name001.message", name, "camelCase")),
                RenameQuickFix(toCamelCase(name))
            )
        }
    }
    
    private fun checkPropertyName(property: KtProperty, holder: ProblemsHolder, strictMode: Boolean) {
        val name = property.name ?: return
        val nameIdentifier = property.nameIdentifier ?: return
        
        if (!shouldInspectByVisibility(property, strictMode)) return
        
        if (property.hasModifier(KtTokens.CONST_KEYWORD)) {
            if (!isScreamingSnakeCase(name)) {
                holder.registerProblem(
                    nameIdentifier,
                    prefixedMessage(InspectionBundle.message("inspection.name001.message", name, "SCREAMING_SNAKE_CASE")),
                    RenameQuickFix(toScreamingSnakeCase(name))
                )
            }
        } else if (property.isTopLevel || property.parent?.parent is KtClass) {
            if (!isCamelCase(name) && !isScreamingSnakeCase(name)) {
                holder.registerProblem(
                    nameIdentifier,
                    prefixedMessage(InspectionBundle.message("inspection.name001.message", name, "camelCase")),
                    RenameQuickFix(toCamelCase(name))
                )
            }
        }
    }
    
    private fun checkPackageName(directive: KtPackageDirective, holder: ProblemsHolder) {
        val packageName = directive.qualifiedName
        if (packageName.isBlank()) return
        
        val parts = packageName.split(".")
        for (part in parts) {
            if (part.isNotBlank() && !isLowercaseWithDots(part)) {
                holder.registerProblem(
                    directive,
                    prefixedMessage(InspectionBundle.message("inspection.name001.message", part, "lowercase"))
                )
                return
            }
        }
    }
    
    private fun shouldInspectByVisibility(declaration: KtDeclaration, strictMode: Boolean): Boolean {
        if (strictMode) return true
        return !declaration.hasModifier(KtTokens.PRIVATE_KEYWORD) &&
               !declaration.hasModifier(KtTokens.PROTECTED_KEYWORD)
    }
    
    private fun isTestFunction(function: KtNamedFunction): Boolean {
        return function.annotationEntries.any { 
            val name = it.shortName?.asString()
            name == "Test" || name == "ParameterizedTest" || name == "RepeatedTest"
        }
    }
    
    companion object {
        fun isPascalCase(name: String): Boolean {
            if (name.isBlank()) return false
            if (!name[0].isUpperCase()) return false
            return !name.contains("_") && name.any { it.isLowerCase() }
        }
        
        fun isCamelCase(name: String): Boolean {
            if (name.isBlank()) return false
            if (!name[0].isLowerCase()) return false
            return !name.contains("_")
        }
        
        fun isScreamingSnakeCase(name: String): Boolean {
            if (name.isBlank()) return false
            return name.all { it.isUpperCase() || it == '_' || it.isDigit() }
        }
        
        fun isLowercaseWithDots(name: String): Boolean {
            return name.all { it.isLowerCase() || it.isDigit() }
        }
        
        fun toPascalCase(name: String): String {
            return name.split("_", "-")
                .joinToString("") { it.lowercase().replaceFirstChar { c -> c.uppercase() } }
        }
        
        fun toCamelCase(name: String): String {
            val pascal = toPascalCase(name)
            return pascal.replaceFirstChar { it.lowercase() }
        }
        
        fun toScreamingSnakeCase(name: String): String {
            return name.replace(Regex("([a-z])([A-Z])"), "$1_$2")
                .replace(Regex("([A-Z]+)([A-Z][a-z])"), "$1_$2")
                .uppercase()
        }
    }
}
