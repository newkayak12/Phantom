// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.vcs.worktree

import com.intellij.dvcs.repo.VcsRepositoryManager
import com.intellij.dvcs.repo.VcsRepositoryMappingListener
import com.intellij.icons.AllIcons
import com.intellij.ide.impl.ProjectUtil
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.popup.JBPopup
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.util.Key
import com.intellij.openapi.util.NlsSafe
import com.intellij.openapi.vcs.changes.ChangeListManager
import com.intellij.openapi.wm.WindowManager
import com.intellij.openapi.wm.ex.StatusBarEx
import com.intellij.openapi.wm.impl.ExpandableComboAction
import java.nio.file.Files
import java.nio.file.Path

/**
 * Main toolbar widget: the current git worktree and how many windows of the same repository are open.
 * Its popup lists those windows and the repository's other worktrees. Everything is read from in-memory VCS state
 * and small files under `.git` on the background update thread; no git process runs.
 */
internal class PhantomWorktreeWidgetAction : ExpandableComboAction(), DumbAware {
  init {
    templatePresentation.setText(PhantomWorktreeBundle.messagePointer("action.Phantom.WorktreeWidget.text"))
    templatePresentation.setDescription(PhantomWorktreeBundle.messagePointer("action.Phantom.WorktreeWidget.description"))
  }

  override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

  override fun update(e: AnActionEvent) {
    val snapshot = e.project?.let(::snapshot)
    e.presentation.isEnabledAndVisible = snapshot != null
    e.presentation.putClientProperty(SNAPSHOT, snapshot)
    if (snapshot == null) return
    val name = snapshot.current.info.name
    val count = snapshot.open.size
    e.presentation.setText(if (count > 1) PhantomWorktreeBundle.message("worktree.widget.text", name, count) else name, false)
    e.presentation.description = snapshot.current.info.root.toString()
  }

  override fun createPopup(event: AnActionEvent): JBPopup? {
    val project = event.project ?: return null
    val snapshot = event.presentation.getClientProperty(SNAPSHOT) ?: snapshot(project) ?: return null
    val group = DefaultActionGroup()
    for (open in snapshot.open) {
      group.add(FocusWorktreeAction(open, rowText(open), open.project == project))
    }
    if (snapshot.others.isNotEmpty()) {
      group.addSeparator()
      val others = DefaultActionGroup.createPopupGroup(PhantomWorktreeBundle.messagePointer("worktree.open.other"))
      snapshot.others.forEach { others.add(OpenWorktreeAction(it)) }
      group.add(others)
    }
    return JBPopupFactory.getInstance()
      .createActionGroupPopup(null, group, event.dataContext, JBPopupFactory.ActionSelectionAid.SPEEDSEARCH, false)
  }

  private fun rowText(open: OpenWorktree): @NlsSafe String {
    val project = open.project
    val branch = open.branch ?: PhantomWorktreeBundle.message("worktree.row.no.branch")
    val changes = PhantomWorktreeBundle.message("worktree.row.changes", ChangeListManager.getInstance(project).allChanges.size)
    val busy = DumbService.isDumb(project) ||
               (WindowManager.getInstance().getStatusBar(project) as? StatusBarEx)?.backgroundProcessModels?.isNotEmpty() == true
    return PhantomWorktreeBundle.message(if (busy) "worktree.row.text.busy" else "worktree.row.text", open.info.name, branch, changes)
  }

  private class FocusWorktreeAction(private val open: OpenWorktree, text: @NlsSafe String, current: Boolean)
    : DumbAwareAction(text, open.info.root.toString(), if (current) AllIcons.Actions.Checked else null) {
    override fun actionPerformed(e: AnActionEvent) {
      if (!open.project.isDisposed) ProjectUtil.focusProjectWindow(open.project, true)
    }
  }

  private class OpenWorktreeAction(private val root: Path)
    : DumbAwareAction(root.fileName?.toString() ?: root.toString(), root.toString(), null) {
    override fun actionPerformed(e: AnActionEvent) {
      ProjectUtil.openOrImport(root, null, true)
    }
  }

  /** Clears cached worktree layout when a project's repositories change. */
  internal class MappingListener : VcsRepositoryMappingListener {
    override fun mappingChanged() = PhantomWorktrees.clear()
  }
}

private class OpenWorktree(val project: Project, val info: WorktreeInfo, val branch: String?)

private class Snapshot(val current: OpenWorktree, val open: List<OpenWorktree>, val others: List<Path>)

private val SNAPSHOT = Key.create<Snapshot>("phantom.worktree.widget.snapshot")

private fun openWorktree(project: Project): OpenWorktree? {
  if (project.isDisposed || project.isDefault) return null
  val repositories = VcsRepositoryManager.getInstance(project).getRepositories()
  if (repositories.isEmpty()) return null
  val basePath = project.basePath
  val repository = repositories.firstOrNull { it.root.path == basePath } ?: repositories.minBy { it.root.path.length }
  val info = PhantomWorktrees.resolve(Path.of(repository.root.path)) ?: return null
  return OpenWorktree(project, info, repository.currentBranchName)
}

private fun snapshot(project: Project): Snapshot? {
  val current = openWorktree(project) ?: return null
  val open = ProjectManager.getInstance().openProjects
    .mapNotNull { if (it == project) current else openWorktree(it) }
    .filter { it.info.commonDir == current.info.commonDir }
    .sortedBy { it.info.name }
  val openRoots = open.map { it.info.root }.toSet()
  val others = PhantomWorktrees.checkoutsOf(current.info.commonDir).filter { it !in openRoots && Files.isDirectory(it) }
  return Snapshot(current, open, others)
}
