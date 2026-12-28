package com.kieronquinn.app.darq.ui

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.widget.ActionMenuView
import androidx.core.view.children
import androidx.core.view.updateLayoutParams
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.appbar.MaterialToolbar
import com.kieronquinn.app.darq.R
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class HeaderAlignmentTest {

    // NOTE: Covers a phone in both orientations and a tablet, which all use different action bar heights.
    @Test
    fun titleStatusAndOverflowShareOneLineInABarWithoutDeadSpace() {
        val problems = listOf("w411dp-h915dp-port-420dpi", "w915dp-h411dp-land-420dpi", "sw800dp-w800dp-h1280dp-port-xhdpi")
            .flatMap { problemsAt(it) }
        assertTrue(problems.joinToString("; "), problems.isEmpty())
    }

    private fun problemsAt(qualifiers: String): List<String> {
        RuntimeEnvironment.setQualifiers(qualifiers)
        val context = ContextThemeWrapper(ApplicationProvider.getApplicationContext(), R.style.AppTheme)
        val metrics = context.resources.displayMetrics
        // NOTE: The two fragment hosts need a running activity, so they inflate as plain views here.
        val inflater = LayoutInflater.from(context).cloneInContext(context)
        inflater.factory2 = object : LayoutInflater.Factory2 {
            override fun onCreateView(parent: View?, name: String, context: Context, attrs: AttributeSet) =
                if (name == "androidx.fragment.app.FragmentContainerView") View(context) else null

            override fun onCreateView(name: String, context: Context, attrs: AttributeSet) = onCreateView(null, name, context, attrs)
        }
        val root = inflater.inflate(R.layout.fragment_container, null)
        val value = TypedValue().also { context.theme.resolveAttribute(android.R.attr.actionBarSize, it, true) }
        val barSize = TypedValue.complexToDimensionPixelSize(value.data, metrics)
        val statusBar = (24 * metrics.density).toInt()
        val collapsing = root.findViewById<View>(R.id.collapsing_toolbar)
        val deadSpace = collapsing.layoutParams.height - barSize

        val toolbar = root.findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = "DarQ Reborn"
        toolbar.setNavigationIcon(R.drawable.ic_back)
        toolbar.menu.add(Menu.NONE, 1, Menu.NONE, "More")
        root.findViewById<View>(R.id.status_container).visibility = View.VISIBLE
        root.findViewById<TextView>(R.id.status_label).text = "Shizuku"
        // NOTE: Mirrors ContainerFragment, which grows the bar by the status bar height and pads the toolbar by the same amount.
        toolbar.updateLayoutParams<ViewGroup.LayoutParams> { height = barSize + statusBar }
        toolbar.setPadding(0, statusBar, 0, 0)
        collapsing.updateLayoutParams<ViewGroup.LayoutParams> { height = barSize + statusBar }
        root.measure(
            View.MeasureSpec.makeMeasureSpec(metrics.widthPixels, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(metrics.heightPixels, View.MeasureSpec.EXACTLY)
        )
        root.layout(0, 0, root.measuredWidth, root.measuredHeight)

        fun centre(view: View) = view.top + view.height / 2f
        val title = centre(toolbar.children.filterIsInstance<TextView>().first { it.text == "DarQ Reborn" })
        val status = centre(toolbar.children.first { it.id == R.id.status_container })
        val menu = toolbar.children.filterIsInstance<ActionMenuView>().first()
        val overflow = menu.top + centre(menu.children.first())

        val back = centre(toolbar.children.filterIsInstance<ImageButton>().first())

        fun off(name: String, other: Float) =
            "$qualifiers $name is ${((other - title) / metrics.density).toInt()}dp off the title".takeIf { abs(other - title) > metrics.density }
        return listOfNotNull(
            off("status", status),
            off("overflow", overflow),
            off("back arrow", back),
            "$qualifiers bar has ${(deadSpace / metrics.density).toInt()}dp of dead space".takeIf { deadSpace != 0 }
        )
    }
}
