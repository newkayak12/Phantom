// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.vcs.worktree

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class PhantomWorktreesTest {
  @TempDir
  lateinit var tmp: Path

  private fun layout(): Triple<Path, Path, Path> {
    val tmp = tmp.toRealPath()
    val main = Files.createDirectories(tmp.resolve("repo"))
    val common = Files.createDirectories(main.resolve(".git"))
    val worktree = Files.createDirectories(tmp.resolve("repo-wt-readme"))
    val admin = Files.createDirectories(common.resolve("worktrees/repo-wt-readme"))
    Files.writeString(worktree.resolve(".git"), "gitdir: $admin\n")
    Files.writeString(admin.resolve("commondir"), "../..\n")
    Files.writeString(admin.resolve("gitdir"), "${worktree.resolve(".git")}\n")
    return Triple(main, worktree, common)
  }

  @Test
  fun mainCheckoutIsNamedAfterTheRepository() {
    val (main, _, common) = layout()
    val info = PhantomWorktrees.read(main)!!
    assertTrue(info.isMain)
    assertEquals(common, info.commonDir)
    assertEquals("repo", info.name)
  }

  @Test
  fun linkedWorktreeIsNamedAfterItsDirectory() {
    val (_, worktree, common) = layout()
    val info = PhantomWorktrees.read(worktree)!!
    assertFalse(info.isMain)
    assertEquals(common, info.commonDir)
    assertEquals("repo-wt-readme", info.name)
  }

  @Test
  fun listsMainCheckoutAndLinkedWorktrees() {
    val (main, worktree, common) = layout()
    assertEquals(listOf(main, worktree), PhantomWorktrees.listCheckouts(common))
  }

  @Test
  fun noGitMeansNoWorktree() {
    assertNull(PhantomWorktrees.read(Files.createDirectories(tmp.resolve("plain"))))
  }
}
