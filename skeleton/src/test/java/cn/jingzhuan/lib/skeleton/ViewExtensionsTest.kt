package cn.jingzhuan.lib.skeleton

import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ViewExtensionsTest {

    @Test
    fun testAsSkeletonCaching() {
        val context = RuntimeEnvironment.getApplication()
        val view = View(context)

        // Initial show
        view.asSkeleton(true)
        val firstDrawable = view.background as? SkeletonDrawable
        assertNotNull("First drawable should not be null", firstDrawable)

        // Hide
        view.asSkeleton(false)

        // Show again
        view.asSkeleton(true)
        val secondDrawable = view.background as? SkeletonDrawable
        assertNotNull("Second drawable should not be null", secondDrawable)

        assertSame("SkeletonDrawable should be cached and reused", firstDrawable, secondDrawable)
    }

    @Test
    fun testAsSkeletonUpdatesRadiusOnReuse() {
        val context = RuntimeEnvironment.getApplication()
        val view = View(context)

        view.asSkeleton(true, radius = 4f)
        val first = view.background as SkeletonDrawable

        // Re-show while already shown with a different radius (or after a
        // density change) must refresh the cached drawable, not ignore it.
        view.asSkeleton(true, radius = 12f)
        val second = view.background as SkeletonDrawable

        assertSame(first, second)
        val density = context.resources.displayMetrics.density
        assertEquals(12f * density, getCornerRadius(second), 0.001f)
    }

    private fun getCornerRadius(drawable: SkeletonDrawable): Float {
        val field = SkeletonDrawable::class.java.getDeclaredField("cornerRadius")
        field.isAccessible = true
        return field.getFloat(drawable)
    }
}
