// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.vcs.ghost

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.registry.RegistryValue
import com.intellij.openapi.util.registry.RegistryValueListener
import com.intellij.openapi.vcs.changes.VcsDirtyScopeManager
import com.intellij.openapi.vcs.impl.LineStatusTrackerSettingListener
import dev.phantom.ide.ghost.PhantomGhostMode

/**
 * Applies a Ghost Mode change to VCS: line status trackers are dropped or installed again, and on leaving Ghost Mode the
 * change lists catch up with the file changes that were not tracked while it was on.
 */
internal class PhantomGhostVcsListener : RegistryValueListener {
  override fun afterValueChanged(value: RegistryValue) {
    if (value.key != PhantomGhostMode.REGISTRY_KEY) return
    val ghost = value.asBoolean()
    ApplicationManager.getApplication().invokeLater {
      ApplicationManager.getApplication().messageBus.syncPublisher(LineStatusTrackerSettingListener.TOPIC).settingsUpdated()
      if (!ghost) {
        for (project in ProjectManager.getInstance().openProjects) {
          if (!project.isDisposed) VcsDirtyScopeManager.getInstance(project).markEverythingDirty()
        }
      }
    }
  }
}
