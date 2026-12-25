// SPDX-License-Identifier: LGPL-2.1-or-later
package org.fcitx.fcitx5.android.ui.main

import android.app.Activity
import android.app.AlertDialog
import android.content.res.Configuration
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.*
import org.fcitx.fcitx5.android.input.keyboard.CodeSwipes

class CodePracticeActivity : Activity() {
    private val prefs by lazy { requireNotNull(CodeSwipes.prefs(this)) }
    private val cells = mutableMapOf<String, TextView>()
    private lateinit var reset: TextView
    private val dark by lazy { resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES }
    private val ink get() = if (dark) 0xffebeff7.toInt() else 0xff192337.toInt()
    private val muted get() = if (dark) 0xffadbccf.toInt() else 0xff53657a.toInt()
    private val blue get() = if (dark) 0xffa9cdff.toInt() else 0xff165aa9.toInt()
    private val paper get() = if (dark) 0xff202937.toInt() else 0xffffffff.toInt()
    private val selected get() = if (dark) 0xff173b65.toInt() else 0xffdeedff.toInt()
    private fun dp(v: Int) = (resources.displayMetrics.density * v).toInt()
    private fun surface(fill: Int, radius: Int = 9) = GradientDrawable().apply {
        cornerRadius = dp(radius).toFloat()
        setColor(fill)
    }
    private fun label(s: String, size: Float, color: Int = ink) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER_VERTICAL
    }
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun action(title: String, run: () -> Unit) = label(title, 14f, blue).apply {
        gravity = Gravity.CENTER
        minHeight = dp(44)
        setPadding(dp(6), 0, dp(6), 0)
        isFocusable = true
        setOnClickListener { run() }
    }
    private fun field() = EditText(this).apply {
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        typeface = Typeface.MONOSPACE
        textSize = 16f
        setTextColor(ink)
        setHintTextColor(muted)
        setPadding(dp(12),dp(12),dp(12),dp(12))
        background = surface(paper)
        gravity = Gravity.TOP or Gravity.START
        isSaveEnabled = false
        importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val page = column().apply {
            setBackgroundColor(if (dark) 0xff111721.toInt() else 0xfff1f5fa.toInt())
            setOnApplyWindowInsetsListener { v, i ->
                val bars = i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
                v.setPadding(bars.left + dp(10), bars.top + dp(6), bars.right + dp(10), bars.bottom)
                i
            }
        }
        val header = LinearLayout(this)
        header.addView(action("‹ 返回") { finish() })
        header.addView(label("自定义上滑键位", 19f).apply {
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(0, -1, 1f))
        reset = action("全部恢复") {
            AlertDialog.Builder(this).setTitle("恢复全部默认键位？")
                .setMessage("所有自定义上滑内容都会被替换。")
                .setNegativeButton("取消", null).setPositiveButton("恢复") { _, _ ->
                    prefs.edit().clear().apply()
                    refresh()
                }.show()
        }
        header.addView(reset)
        page.addView(header, -1, dp(50))
        val body = column()
        body.addView(label("点字母修改上滑内容。点按、下滑和长按保持原样。", 14f, muted).apply {
            setPadding(dp(6),dp(8),dp(6),dp(14))
        })
        val board = column().apply { layoutDirection = View.LAYOUT_DIRECTION_LTR }
        for (row in listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")) {
            val keys = LinearLayout(this)
            val offset = (10 - row.length) / 2f
            keys.addView(Space(this), LinearLayout.LayoutParams(0, 0, offset))
            for (ch in row) {
                val key = ch.toString()
                val cell = column().apply {
                    gravity = Gravity.CENTER
                    isFocusable = true
                    setOnClickListener { editKey(key) }
                }
                val hint = label("", 13f, blue).apply {
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    isSingleLine = true
                    setAutoSizeTextTypeUniformWithConfiguration(8, 13, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                }
                cells[key] = hint
                cell.addView(hint, -1, dp(23))
                cell.addView(label(key, 17f).apply { gravity = Gravity.CENTER }, -1, dp(25))
                keys.addView(cell, LinearLayout.LayoutParams(0, dp(61), 1f).apply {
                    setMargins(dp(2),dp(3),dp(2),dp(3))
                })
            }
            keys.addView(Space(this), LinearLayout.LayoutParams(0, 0, offset))
            board.addView(keys)
        }
        body.addView(board)
        body.addView(label("蓝底表示已修改，长片段只显示开头。", 13f, muted).apply {
            setPadding(dp(6), dp(10), dp(6), dp(14))
        })
        val practice = field().apply { hint = "点这里试打，内容不会保存或运行" }
        val tools = LinearLayout(this)
        tools.addView(label("试打", 16f).apply { setPadding(dp(6),0,0,0) }, LinearLayout.LayoutParams(0,-1,1f))
        tools.addView(action("清空") { practice.text.clear() })
        body.addView(tools)
        body.addView(practice, -1, dp(116))
        body.setPadding(0,0,0,dp(24))
        page.addView(ScrollView(this).apply { addView(body) }, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(page)
        val flags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        window.insetsController?.setSystemBarsAppearance(if (dark) 0 else flags, flags)
        refresh()
    }

    private fun refresh() {
        for ((key, label) in cells) {
            val value = CodeSwipes.value(prefs, key)
            label.text = CodeSwipes.hint(value).ifEmpty { "—" }
            (label.parent as View).apply {
                background = surface(if (prefs.contains(key)) selected else paper)
                contentDescription = "$key 上滑 " + value.ifEmpty { "已关闭" }
            }
        }
        reset.isEnabled = prefs.all.isNotEmpty()
        reset.alpha = if (reset.isEnabled) 1f else .42f
    }

    private fun editKey(key: String) {
        val input = field().apply {
            minLines = 2
            maxLines = 4
            background = surface(if (dark) 0xff212d40.toInt() else 0xffeff4fb.toInt())
            hint = "留空关闭这个键的上滑"
            filters = arrayOf(InputFilter.LengthFilter(128))
            setText(CodeSwipes.value(prefs, key))
            selectAll()
        }
        val body = column().apply { setPadding(dp(20),dp(12),dp(20),0) }
        body.addView(input)
        val chips = LinearLayout(this)
        for (s in listOf("清空","恢复默认","=>","===","!==","?.","??","...","//","++","--","**","&&","||","{}","[]","()",";","const ","let ","console.log()")) {
            chips.addView(action(s) {
                input.setText(when(s) {
                    "清空" -> ""
                    "恢复默认" -> CodeSwipes.defaults.getValue(key)
                    else -> s
                })
                input.setSelection(input.length())
            }.apply { background = surface(selected) }, LinearLayout.LayoutParams(-2,dp(40)).apply {
                setMargins(0,dp(10),dp(6),dp(6))
            })
        }
        body.addView(HorizontalScrollView(this).apply { addView(chips) })
        val box = AlertDialog.Builder(this, if (dark) AlertDialog.THEME_DEVICE_DEFAULT_DARK else AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
            .setTitle("$key 键上滑").setView(body)
            .setNegativeButton("取消", null)
            .setPositiveButton("保存") { _, _ ->
                CodeSwipes.save(prefs, key, input.text.toString())
                refresh()
            }.create()
        box.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        box.show()
        input.requestFocus()
        input.post { input.windowInsetsController?.show(WindowInsets.Type.ime()) }
    }
}
