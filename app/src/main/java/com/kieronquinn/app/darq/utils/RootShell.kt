package com.kieronquinn.app.darq.utils

import com.topjohnwu.superuser.NoShellException
import com.topjohnwu.superuser.Shell

// NOTE: Open the main shell before asking whether root is granted.
// NOTE: Without a shell libsu 6 answers from a guess, which stays false on a rooted device until a shell exists.
fun hasRootShell(): Boolean = try {
    Shell.getShell().isRoot
} catch (e: NoShellException) {
    false
}
