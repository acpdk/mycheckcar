package dev.acpdk.rules

import com.intellij.psi.PsiComment
import com.intellij.psi.util.PsiTreeUtil
import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtFile

class NoComments(config: Config) : Rule(config, "Code carries its meaning through names and types; rationale lives in PLAN.md and commits.") {
    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java).forEach {
            report(Finding(Entity.from(it), "Remove the comment: rename, extract or explain it in the commit message."))
        }
    }
}
