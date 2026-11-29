// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.vcs.worktree

import com.intellij.openapi.diagnostic.logger
import org.jetbrains.annotations.ApiStatus
import dev.phantom.ide.checkout.CheckoutRole
import dev.phantom.ide.checkout.GitCheckouts
import java.nio.file.Files
import java.nio.file.Path
import java.util.Optional
import java.util.concurrent.ConcurrentHashMap

/** A git checkout of a repository: the main one (`.git` directory) or a linked worktree. */
@ApiStatus.Internal
data class WorktreeInfo(val root: Path, val commonDir: Path, val isMain: Boolean) {
  /** The worktree directory name; for the main checkout, the repository name (the directory holding `.git`). */
  val name: String
    get() = ((if (isMain) commonDir.parent else root) ?: root).fileName?.toString() ?: root.toString()
}

/** Reads worktree layout from files under `.git` only, without running git. Results are cached; call [clear] on repository changes. */
@ApiStatus.Internal
object PhantomWorktrees {
  private const val LIST_TTL_MS = 10_000L

  private val checkouts = ConcurrentHashMap<Path, Optional<WorktreeInfo>>()
  private val lists = ConcurrentHashMap<Path, Pair<Long, List<Path>>>()

  fun resolve(root: Path): WorktreeInfo? = checkouts.computeIfAbsent(root) { Optional.ofNullable(read(it)) }.orElse(null)

  /** The main checkout and every linked worktree git records in `<common>/worktrees/<name>/gitdir`. */
  fun checkoutsOf(commonDir: Path): List<Path> {
    val now = System.currentTimeMillis()
    lists[commonDir]?.let { (time, value) -> if (now - time < LIST_TTL_MS) return value }
    val value = listCheckouts(commonDir)
    lists[commonDir] = now to value
    return value
  }

  fun clear() {
    checkouts.clear()
    lists.clear()
  }

  fun read(root: Path): WorktreeInfo? {
    val checkout = try {
      GitCheckouts.resolve(root)
    }
    catch (e: Exception) {
      logger<PhantomWorktrees>().debug("Cannot read the git checkout at $root", e)
      null
    } ?: return null
    return WorktreeInfo(root, checkout.commonDir, checkout.role != CheckoutRole.WORKTREE)
  }

  fun listCheckouts(commonDir: Path): List<Path> {
    val result = mutableListOf<Path>()
    commonDir.parent?.let { result.add(it) }
    val worktrees = commonDir.resolve("worktrees")
    if (!Files.isDirectory(worktrees)) return result
    try {
      Files.list(worktrees).use { it.toList() }.sorted().forEach { entry ->
        val gitDirFile = entry.resolve("gitdir")
        if (Files.isRegularFile(gitDirFile)) {
          val dotGit = entry.resolve(Files.readString(gitDirFile).trim()).normalize()
          dotGit.parent?.let { result.add(it) }
        }
      }
    }
    catch (e: Exception) {
      logger<PhantomWorktrees>().debug("Cannot list worktrees of $commonDir", e)
    }
    return result.distinct()
  }
}
