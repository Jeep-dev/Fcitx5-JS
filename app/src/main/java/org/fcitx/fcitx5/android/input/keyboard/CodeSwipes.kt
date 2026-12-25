// SPDX-License-Identifier: LGPL-2.1-or-later
package org.fcitx.fcitx5.android.input.keyboard

import android.content.Context
import android.content.SharedPreferences
import android.os.UserManager

/** Literal up-swipes on the three QWERTY rows. Brackets mirror across the midline. */
internal object CodeSwipes {
    val defaults = mapOf(
        "Q" to "`", "W" to "$", "E" to "[", "R" to "{", "T" to "(",
        "Y" to ")", "U" to "}", "I" to "]", "O" to ":", "P" to ";",
        "A" to "&", "S" to "&&", "D" to "<", "F" to "=", "G" to "=>",
        "H" to "===", "J" to ">", "K" to "||", "L" to "|",
        "Z" to "%", "X" to "_", "C" to "...", "V" to "?.",
        "B" to "??", "N" to "!==", "M" to "//"
    )

    // Store only overrides. Never make private snippets available before first unlock.
    fun prefs(context: Context): SharedPreferences? {
        if (context.getSystemService(UserManager::class.java)?.isUserUnlocked != true) return null
        return context.applicationContext.getSharedPreferences("code_swipes", Context.MODE_PRIVATE)
    }

    fun value(prefs: SharedPreferences?, key: String): String =
        prefs?.getString(key, null) ?: defaults.getValue(key)

    fun save(prefs: SharedPreferences, key: String, text: String) {
        val editor = prefs.edit()
        if (text == defaults.getValue(key)) editor.remove(key) else editor.putString(key, text)
        editor.apply()
    }

    fun hint(text: String): String {
        val visible = text.replace(" ", "␣").replace("\n", "↵").replace("\t", "⇥")
        return if (visible.codePointCount(0, visible.length) <= 3) visible
            else visible.substring(0, visible.offsetByCodePoints(0, 2)) + "…"
    }
}
