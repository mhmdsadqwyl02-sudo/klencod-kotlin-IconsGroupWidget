package com.iconsgroup.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService

class GridService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val id = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        return Factory(applicationContext, id)
    }

    private class Factory(private val ctx: Context, private val id: Int) : RemoteViewsFactory {
        private var data = WidgetData()

        override fun onCreate() { data = Store.load(ctx, id) }
        override fun onDataSetChanged() { data = Store.load(ctx, id) }
        override fun onDestroy() {}
        override fun getCount(): Int = data.items.size
        override fun getLoadingView(): RemoteViews? = null
        override fun getViewTypeCount(): Int = 1
        override fun getItemId(position: Int): Long = position.toLong()
        override fun hasStableIds(): Boolean = true

        override fun getViewAt(position: Int): RemoteViews {
            val s = data.settings
            val item = data.items.getOrNull(position) ?: return RemoteViews(ctx.packageName, R.layout.widget_item)
            val rv = RemoteViews(ctx.packageName, R.layout.widget_item)

            val sizeDp = 56f * s.scale / 100f
            val box = minOf(ctx.dp(56), 160)
            var bmp = Renderer.itemBitmap(ctx, item, box)

            if (Build.VERSION.SDK_INT >= 31) {
                // Android 12+: نغيّر حجم الأيقونة مباشرة (تكبير وتصغير)
                rv.setViewLayoutWidth(R.id.icon, sizeDp, TypedValue.COMPLEX_UNIT_DIP)
                rv.setViewLayoutHeight(R.id.icon, sizeDp, TypedValue.COMPLEX_UNIT_DIP)
            } else if (bmp != null && s.scale < 100) {
                // أقدم من Android 12: التصغير فقط عبر رسم الأيقونة داخل صندوق ثابت
                val out = Bitmap.createBitmap(box, box, Bitmap.Config.ARGB_8888)
                val k = s.scale / 100f
                val w = (box * k).toInt().coerceAtLeast(8)
                val off = (box - w) / 2f
                Canvas(out).drawBitmap(Bitmap.createScaledBitmap(bmp, w, w, true), off, off, null)
                bmp = out
            }
            if (bmp != null) rv.setImageViewBitmap(R.id.icon, bmp)

            val sp = ctx.dp(s.spacing.coerceIn(0, 24)) / 2
            rv.setViewPadding(R.id.item, sp, sp, sp, sp)

            if (s.labels) {
                rv.setViewVisibility(R.id.label, View.VISIBLE)
                rv.setTextViewText(
                    R.id.label,
                    if (item.isFolder) item.folderName else ctx.appLabel(item.pkg)
                )
            } else {
                rv.setViewVisibility(R.id.label, View.GONE)
            }

            // يُدمج مع قالب الـ PendingIntent في Renderer
            val fill = Intent().apply {
                if (item.isFolder) {
                    putExtra(ClickActivity.EXTRA_FOLDER, position)
                } else {
                    putExtra(ClickActivity.EXTRA_PKG, item.pkg)
                }
            }
            rv.setOnClickFillInIntent(R.id.item, fill)
            return rv
        }
    }
}
