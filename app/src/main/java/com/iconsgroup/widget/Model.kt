package com.iconsgroup.widget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * عنصر داخل الويدجت: إما تطبيق (pkg) أو مجلد (folderName + children).
 */
data class Item(
    val pkg: String = "",
    val folderName: String = "",
    val children: List<String> = emptyList()
) {
    val isFolder: Boolean get() = folderName.isNotEmpty()

    fun toJson(): JSONObject = JSONObject().apply {
        put("pkg", pkg)
        put("folder", folderName)
        put("children", JSONArray(children))
    }

    companion object {
        fun fromJson(o: JSONObject): Item {
            val arr = o.optJSONArray("children") ?: JSONArray()
            return Item(
                pkg = o.optString("pkg"),
                folderName = o.optString("folder"),
                children = List(arr.length()) { arr.getString(it) }
            )
        }
    }
}

/**
 * إعدادات الويدجت (نفس خيارات الفيديو: الحجم، التحريك X/Y، اتجاه الجانب، الشبكة).
 */
data class Settings(
    var scale: Int = 100,          // الحجم % (50..200)
    var columns: Int = 4,          // عدد الأعمدة (1..8)
    var spacing: Int = 4,          // التباعد dp (0..24)
    var offX: Int = 0,             // إزاحة أفقية dp (0..300)
    var offY: Int = 0,             // إزاحة عمودية dp (0..300)
    var rightSide: Boolean = false, // الإزاحة X تُحسب من اليمين بدل اليسار
    var bottomSide: Boolean = false, // الإزاحة Y تُحسب من الأسفل بدل الأعلى
    var labels: Boolean = false,   // إظهار الأسماء
    var bgAlpha: Int = 0           // شفافية الخلفية % (0 = شفاف تماماً)
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("scale", scale); put("columns", columns); put("spacing", spacing)
        put("offX", offX); put("offY", offY)
        put("rightSide", rightSide); put("bottomSide", bottomSide)
        put("labels", labels); put("bgAlpha", bgAlpha)
    }

    companion object {
        fun fromJson(o: JSONObject) = Settings(
            scale = o.optInt("scale", 100),
            columns = o.optInt("columns", 4),
            spacing = o.optInt("spacing", 4),
            offX = o.optInt("offX", 0),
            offY = o.optInt("offY", 0),
            rightSide = o.optBoolean("rightSide", false),
            bottomSide = o.optBoolean("bottomSide", false),
            labels = o.optBoolean("labels", false),
            bgAlpha = o.optInt("bgAlpha", 0)
        )
    }
}

data class WidgetData(
    val settings: Settings = Settings(),
    val items: MutableList<Item> = mutableListOf()
)

/** تخزين بيانات كل ويدجت (حسب appWidgetId) في SharedPreferences بصيغة JSON. */
object Store {
    private const val PREFS = "iconsgroup"

    fun load(ctx: Context, id: Int): WidgetData {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("w$id", null)
            ?: return WidgetData()
        return try {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("items") ?: JSONArray()
            WidgetData(
                settings = Settings.fromJson(o.optJSONObject("settings") ?: JSONObject()),
                items = MutableList(arr.length()) { Item.fromJson(arr.getJSONObject(it)) }
            )
        } catch (e: Exception) {
            WidgetData()
        }
    }

    fun save(ctx: Context, id: Int, data: WidgetData) {
        val o = JSONObject().apply {
            put("settings", data.settings.toJson())
            put("items", JSONArray().also { a -> data.items.forEach { a.put(it.toJson()) } })
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("w$id", o.toString()).apply()
    }

    fun delete(ctx: Context, id: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("w$id").apply()
    }
}
