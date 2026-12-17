package com.iconsgroup.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * النافذة المنبثقة التي تعرض تطبيقات المجلد (تفتح عند الضغط على أيقونة مجلد).
 * EXTRA_INDEX = -1 يعني: اعرض كل تطبيقات الويدجت (ويدجت المجلد).
 */
class FolderPopupActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val idx = intent.getIntExtra(EXTRA_INDEX, -1)
        val data = Store.load(this, id)

        val folder = data.items.getOrNull(idx)?.takeIf { it.isFolder }
        val pkgs = folder?.children
            ?: data.items.flatMap { if (it.isFolder) it.children else listOf(it.pkg) }.distinct()
        val title = folder?.folderName ?: getString(R.string.widget_folder_label)

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(0xF2121212.toInt(), dp(26))
            setPadding(dp(16), dp(12), dp(16), dp(16))
        }

        // الرأس: اسم المجلد + زر الإعدادات
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextView(this).apply {
            text = title
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        header.addView(TextView(this).apply {
            text = "⚙"
            setTextColor(0xFFB0B0B0.toInt())
            textSize = 20f
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setOnClickListener {
                startActivity(
                    Intent(this@FolderPopupActivity, ConfigActivity::class.java)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                )
                finish()
            }
        })
        card.addView(header)

        if (pkgs.isEmpty()) {
            card.addView(TextView(this).apply {
                text = getString(R.string.empty_folder)
                setTextColor(0xFFB0B0B0.toInt())
                setPadding(0, dp(24), 0, dp(24))
                gravity = Gravity.CENTER
            })
        } else {
            val cols = 4
            val iconPx = dp(52)
            pkgs.chunked(cols).forEach { rowPkgs ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, dp(10), 0, 0)
                }
                rowPkgs.forEach { pkg -> row.addView(cell(pkg, iconPx)) }
                // خلايا فارغة لتبقى الأعمدة متساوية
                repeat(cols - rowPkgs.size) {
                    row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
                }
                card.addView(row)
            }
        }

        setContentView(ScrollView(this).apply { addView(card, MATCH_PARENT, WRAP_CONTENT) })
        window.setLayout((resources.displayMetrics.widthPixels * 0.88f).toInt(), WRAP_CONTENT)
        window.setGravity(Gravity.CENTER)
        setFinishOnTouchOutside(true)
    }

    private fun cell(pkg: String, iconPx: Int): View {
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(2), dp(4), dp(2), dp(4))
            setOnClickListener {
                launchPkg(pkg)
                finish()
            }
        }
        v.addView(ImageView(this).apply {
            setImageBitmap(Renderer.appBitmap(this@FolderPopupActivity, pkg, iconPx))
        }, LinearLayout.LayoutParams(iconPx, iconPx))
        v.addView(TextView(this).apply {
            text = appLabel(pkg)
            setTextColor(Color.WHITE)
            textSize = 11f
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
        }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        return v.also { it.layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f) }
    }

    companion object {
        const val EXTRA_INDEX = "folder_index"
    }
}
