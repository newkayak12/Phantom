// Copyright 2026 Phantom contributors. Use of this source code is governed by the Apache 2.0 license.
package dev.phantom.vcs.worktree

import com.intellij.DynamicBundle
import org.jetbrains.annotations.Nls
import org.jetbrains.annotations.NonNls
import org.jetbrains.annotations.PropertyKey
import java.util.function.Supplier

@NonNls
private const val BUNDLE = "messages.PhantomWorktreeBundle"

internal object PhantomWorktreeBundle {
  private val instance = DynamicBundle(PhantomWorktreeBundle::class.java, BUNDLE)

  @Nls
  @JvmStatic
  fun message(@NonNls @PropertyKey(resourceBundle = BUNDLE) key: String, vararg params: Any): String = instance.getMessage(key, *params)

  @JvmStatic
  fun messagePointer(@NonNls @PropertyKey(resourceBundle = BUNDLE) key: String, vararg params: Any): Supplier<@Nls String> =
    instance.getLazyMessage(key, *params)
}
