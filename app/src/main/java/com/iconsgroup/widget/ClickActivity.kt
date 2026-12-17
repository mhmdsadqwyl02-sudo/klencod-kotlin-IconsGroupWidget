package com.iconsgroup.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle

/**
 * وسيط شفاف: يستلم الضغطة من الويدجت ثم
 *  - يشغّل التطبيق، أو
 *  - يفتح نافذة المجلد المنبثقة.
 */
class ClickActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val pkg = intent.getStringExtra(EXTRA_PKG)
        val folder = intent.getIntExtra(EXTRA_FOLDER, -1)

        when {
            !pkg.isNullOrEmpty() -> launchPkg(pkg)
            folder >= 0 -> startActivity(
                Intent(this, FolderPopupActivity::class.java)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                    .putExtra(FolderPopupActivity.EXTRA_INDEX, folder)
            )
        }
        finish()
    }

    companion object {
        const val EXTRA_PKG = "pkg"
        const val EXTRA_FOLDER = "folder_index"
    }
}
