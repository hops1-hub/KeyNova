package com.example.mykeyboard

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class MyKeyboardService : InputMethodService() {

    private var shift = false
    private var numeric = false

    private val letters1 = listOf("q","w","e","r","t","y","u","i","o","p")
    private val letters2 = listOf("a","s","d","f","g","h","j","k","l")
    private val letters3 = listOf("⇧","z","x","c","v","b","n","m","⌫")
    private val letters4 = listOf("123", ",", " ", ".", "🌐", "⏎")

    private val nums1 = listOf("1","2","3","4","5","6","7","8","9","0")
    private val nums2 = listOf("@","#","$","%","&","-","+","(",")","/")
    private val nums3 = listOf("=","*","\"","'",":",";","!","?","⌫")
    private val nums4 = listOf("ABC", ",", " ", ".", "🌐", "⏎")

    override fun onCreateInputView(): View = build()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        shift = false
        numeric = false
        setInputView(build())
    }

    private fun build(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#151515"))
            setPadding(dp(4), dp(10), dp(4), dp(10))
        }
        val rows = if (numeric) listOf(nums1, nums2, nums3, nums4)
                   else listOf(letters1, letters2, letters3, letters4)
        rows.forEach { addRow(root, it) }
        return root
    }

    private fun addRow(parent: LinearLayout, keys: List<String>) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58))
        }
        for (k in keys) {
            val label = if (k.length == 1 && k[0].isLetter() && shift) k.uppercase() else k
            val btn = Button(this).apply {
                text = label
                isAllCaps = false
                textSize = 18f
                minWidth = 0
                minimumWidth = 0
                setPadding(0, 0, 0, 0)
                stateListAnimator = null
                setTextColor(Color.WHITE)
                background = keyBg(if (isSpecial(k)) "#3A3A3A" else "#2B2B2B")
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT,
                    if (k == " ") 4f else 1f
                ).apply { setMargins(dp(2), dp(2), dp(2), dp(2)) }
                setOnClickListener { onKey(k) }
            }
            row.addView(btn)
        }
        parent.addView(row)
    }

    private fun isSpecial(k: String) =
        k in setOf("⇧", "⌫", "123", "ABC", "🌐", "⏎")

    private fun keyBg(color: String): Drawable {
        val content = GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(8).toFloat()
        }
        return RippleDrawable(
            ColorStateList.valueOf(Color.parseColor("#66FFFFFF")), content, null)
    }

    private fun onKey(k: String) {
        val ic = currentInputConnection ?: return
        currentInputView?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        when (k) {
            "⇧" -> { shift = !shift; setInputView(build()) }
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "123", "ABC" -> { numeric = !numeric; setInputView(build()) }
            "🌐" -> switchToNextInputMethod(false)
            "⏎" -> {
                val ei = currentInputEditorInfo
                val multiline = ei != null &&
                        (ei.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
                if (!multiline && sendDefaultEditorAction(true)) return
                ic.commitText("\n", 1)
            }
            " " -> ic.commitText(" ", 1)
            else -> {
                val t = if (shift) k.uppercase() else k
                ic.commitText(t, 1)
                if (shift) { shift = false; setInputView(build()) }
            }
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
