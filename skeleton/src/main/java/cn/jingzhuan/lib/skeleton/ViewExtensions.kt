package cn.jingzhuan.lib.skeleton

import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.View

fun View.asSkeleton(show: Boolean, radius: Float = 4f) {
    val isCurrentlyShown = getTag(R.id.skeleton_is_shown) as? Boolean ?: false

    if (show) {
        val radiusPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            radius,
            resources.displayMetrics
        )
        var skeletonDrawable = getTag(R.id.skeleton_cached_drawable) as? SkeletonDrawable
        if (skeletonDrawable == null) {
            skeletonDrawable = SkeletonDrawable(cornerRadius = radiusPx)
            setTag(R.id.skeleton_cached_drawable, skeletonDrawable)
        } else {
            skeletonDrawable.updateCornerRadius(radiusPx)
        }
        if (isCurrentlyShown) return
        // Enable skeleton
        // Save original background
        setTag(R.id.skeleton_original_background, background)
        background = skeletonDrawable
        skeletonDrawable.start()

        setTag(R.id.skeleton_is_shown, true)
    } else if (!show && isCurrentlyShown) {
        // Disable skeleton
        val skeleton = background as? SkeletonDrawable
        skeleton?.stop()

        // Restore original background
        val originalBackground = getTag(R.id.skeleton_original_background) as? Drawable
        background = originalBackground

        setTag(R.id.skeleton_original_background, null)
        setTag(R.id.skeleton_is_shown, false)
    }
}
