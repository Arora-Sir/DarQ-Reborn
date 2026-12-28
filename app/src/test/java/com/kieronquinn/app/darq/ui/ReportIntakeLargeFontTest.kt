package com.kieronquinn.app.darq.ui

import android.app.Application
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.kieronquinn.app.darq.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w411dp-h915dp-420dpi")
class ReportIntakeLargeFontTest {

    // NOTE: The toggle group keeps its buttons on one line, so every translation of the two report types has to fit at 1.5x font.
    @Test
    fun reportTypeLabelsFitOnOneLineInEveryLanguage() {
        RuntimeEnvironment.setFontScale(1.5f)
        val labels = mutableSetOf<String>()
        val cutOff = listOf("en", "hi", "uk", "zh-rCN").flatMap { language ->
            RuntimeEnvironment.setQualifiers("+$language")
            val context = ContextThemeWrapper(ApplicationProvider.getApplicationContext(), R.style.AppTheme)
            val view = LayoutInflater.from(context).inflate(R.layout.fragment_bottom_sheet_report_intake, null)
            val width = context.resources.displayMetrics.widthPixels
            view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            listOf(R.id.report_issue_bug, R.id.report_issue_feature).mapNotNull { id ->
                val button = view.findViewById<TextView>(id)
                labels += button.text.toString()
                val cut = button.layout.getEllipsisCount(0)
                "$language ${button.text} cut=$cut".takeIf { cut > 0 || button.layout.lineCount != 1 }
            }
        }
        assertTrue(cutOff.joinToString(), cutOff.isEmpty())
        // NOTE: Guards against the language switch silently testing English four times.
        assertEquals(labels.joinToString(), 8, labels.size)
    }
}
