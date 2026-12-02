// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.ide.plugins

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.extensions.PluginId
import dev.phantom.ide.PhantomIdeBundle
import org.jetbrains.annotations.ApiStatus
import java.util.concurrent.ConcurrentHashMap

/**
 * The `aliases` of the GitHub plugin repositories the plugin manager has read, so that installing a plugin which depends on
 * an IntelliJ plugin or module Phantom replaces (`com.intellij.java`) installs the Phantom plugin providing it (`dev.phantom.java`).
 */
@ApiStatus.Internal
object PhantomDependencyAliases {
  private val byRepository = ConcurrentHashMap<String, List<GitHubPluginRepository.Provider>>()

  fun remember(repository: String, providers: List<GitHubPluginRepository.Provider>) {
    byRepository[repository] = providers
  }

  /** The plugin that is [dependencyId] or provides it (see [aliasOwner]), or null when none does (then the id is resolved as usual). */
  @JvmStatic
  fun resolve(dependencyId: String): PluginId? =
    aliasOwner(byRepository.values.flatten(), dependencyId)?.let { PluginId.getId(it.id) }

  /**
   * The provider whose id or aliases name [dependencyId]. A plugin descriptor depends on content modules (`intellij.gradle`) where
   * the repository metadata names the plugin (`com.intellij.gradle`), so a module id `intellij.x` also matches the alias `com.intellij.x`.
   */
  @JvmStatic
  fun aliasOwner(providers: List<GitHubPluginRepository.Provider>, dependencyId: String): GitHubPluginRepository.Provider? =
    providers.firstOrNull { it.provides(dependencyId) }
    ?: if (dependencyId.startsWith("intellij.")) providers.firstOrNull { "com.$dependencyId" in it.aliases } else null

  /** Tells the user which required dependencies of [pluginName] no plugin repository provides, so it stays disabled after install. */
  @JvmStatic
  fun reportUnresolved(pluginName: String, dependencyIds: Collection<String>) {
    if (dependencyIds.isEmpty()) return
    NotificationGroupManager.getInstance().getNotificationGroup("Phantom Plugins")
      .createNotification(PhantomIdeBundle.message("phantom.plugins.unresolved.dependency.title"),
                          PhantomIdeBundle.message("phantom.plugins.unresolved.dependency.content", pluginName, dependencyIds.joinToString(", ")),
                          NotificationType.WARNING)
      .notify(null)
  }
}
