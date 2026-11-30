// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.lang.ghost

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer
import com.intellij.codeInsight.daemon.impl.HighlightInfo
import com.intellij.codeInsight.daemon.impl.InlayHintsPassFactoryInternal
import com.intellij.codeInsight.hints.codeVision.ModificationStampUtil
import com.intellij.codeInsight.hints.declarative.impl.DeclarativeInlayHintsPassFactory
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.impl.DocumentMarkupModel
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.registry.RegistryValue
import com.intellij.openapi.util.registry.RegistryValueListener
import com.intellij.psi.PsiManager
import com.intellij.ui.EditorNotifications
import com.intellij.xml.breadcrumbs.reinitBreadcrumbsInAllEditors
import dev.phantom.ide.ghost.PhantomGhostEssential
import dev.phantom.ide.ghost.PhantomGhostMode

/**
 * Applies a Ghost Mode change: mirrors it onto essential highlighting, makes the inlay hint and code vision passes run again
 * so hints left from before disappear (or come back), re-reads editor settings (sticky lines) and breadcrumbs, and refreshes
 * the editor banner. On entering Ghost Mode it also drops existing highlighting results and PSI caches and asks for one GC,
 * so memory held by the full analysis is released. Instantiated on the first registry change.
 */
internal class PhantomGhostModeListener : RegistryValueListener {
  override fun afterValueChanged(value: RegistryValue) {
    if (value.key != PhantomGhostMode.REGISTRY_KEY) return
    val ghost = value.asBoolean()
    PhantomGhostEssential.sync(ghost)
    ApplicationManager.getApplication().invokeLater {
      InlayHintsPassFactoryInternal.forceHintsUpdateOnNextPass()
      DeclarativeInlayHintsPassFactory.resetModificationStamp()
      ModificationStampUtil.clearModificationStamp()
      for (project in ProjectManager.getInstance().openProjects) {
        if (project.isDisposed) continue
        if (ghost) dropAnalysisResults(project)
        DaemonCodeAnalyzer.getInstance(project).restart("Ghost Mode changed")
        reinitBreadcrumbsInAllEditors(project, true)
      }
      EditorFactory.getInstance().refreshAllEditors()
      EditorNotifications.updateAll()
      if (ghost) {
        @Suppress("CallToSystemGC")
        ApplicationManager.getApplication().executeOnPooledThread { System.gc() }
      }
    }
  }

  private fun dropAnalysisResults(project: Project) {
    for (editor in EditorFactory.getInstance().allEditors) {
      if (editor.project != project) continue
      val model = DocumentMarkupModel.forDocument(editor.document, project, false) ?: continue
      for (highlighter in model.allHighlighters) {
        if (HighlightInfo.fromRangeHighlighter(highlighter) != null) highlighter.dispose()
      }
    }
    PsiManager.getInstance(project).dropPsiCaches()
  }
}
