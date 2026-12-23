// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.projectImport

import com.intellij.openapi.module.ModifiableModuleModel
import com.intellij.openapi.module.Module
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ui.configuration.ModulesProvider
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.packaging.artifacts.ModifiableArtifactModel
import com.intellij.platform.CommandLineProjectOpenProcessor
import com.intellij.platform.PlatformProjectOpenProcessor
import com.intellij.projectImport.DeprecatedProjectBuilderForImport
import com.intellij.projectImport.ProjectImportBuilder
import com.intellij.projectImport.ProjectImportProvider
import com.intellij.projectImport.ProjectOpenProcessor
import javax.swing.Icon

/**
 * Import providers for every [ProjectOpenProcessor] that no import provider in [providers] covers yet, so File | New |
 * Project from Existing Sources lists what plugins can open (Swift packages and Xcode projects, Maven when installed)
 * and grows with them. Upstream lists only `projectImportProvider` extensions, which few plugins register.
 *
 * A provider counts as covering a processor when its builder is a [DeprecatedProjectBuilderForImport] for it, as
 * Gradle's and Maven's are. The platform's fallback processors open any folder and stay out of the list.
 */
internal fun openProcessorImportProviders(providers: List<ProjectImportProvider>): List<ProjectImportProvider> {
  val covered = providers.mapNotNullTo(HashSet()) { (it.builder as? DeprecatedProjectBuilderForImport)?.getProjectOpenProcessor()?.javaClass }
  return ProjectOpenProcessor.EXTENSION_POINT_NAME.extensionList
    .filter { it !is PlatformProjectOpenProcessor && it !is CommandLineProjectOpenProcessor && it.javaClass.name != FOLDER_PROCESSOR }
    .filter { it.javaClass !in covered }
    .map(::OpenProcessorImportProvider)
}

// FolderProjectOpenProcessor is internal to platform-impl and, when its registry key is on, opens any directory.
private const val FOLDER_PROCESSOR = "com.intellij.platform.FolderProjectOpenProcessor"

/**
 * Imports by opening: ImportModuleAction.openProject hands a [DeprecatedProjectBuilderForImport] to
 * ProjectUtil.openOrImport with its processor, so the result is the same as File | Open on that folder.
 */
private class OpenProcessorImportProvider(private val processor: ProjectOpenProcessor) :
  ProjectImportProvider(OpenProcessorImportBuilder(processor)) {
  override fun getId(): String = "phantom.openProcessor." + processor.javaClass.name

  override fun canImport(fileOrDirectory: VirtualFile, project: Project?): Boolean = processor.canOpenProject(fileOrDirectory)

  // Opening creates a project; there is no module to add to an open one.
  override fun canImportModule(): Boolean = false
}

private class OpenProcessorImportBuilder(private val processor: ProjectOpenProcessor) :
  ProjectImportBuilder<Any>(), DeprecatedProjectBuilderForImport {
  override fun getName(): String = processor.name

  override fun getIcon(): Icon? = processor.icon

  override fun isMarked(element: Any): Boolean = true

  override fun setOpenProjectSettingsAfter(on: Boolean) {}

  override fun commit(
    project: Project?,
    model: ModifiableModuleModel?,
    modulesProvider: ModulesProvider?,
    artifactModel: ModifiableArtifactModel?,
  ): List<Module> = emptyList()

  override fun getProjectOpenProcessor(): ProjectOpenProcessor = processor
}
