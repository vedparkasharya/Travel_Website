package com.ved.stickerverse

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(15, 16, 29)
    private val panel = Color.rgb(31, 33, 52)
    private val muted = Color.rgb(166, 168, 190)
    private val purple = Color.rgb(137, 111, 255)
    private val packs = listOf(
        Pack("StickerVerse Reactions", "Funny replies & everyday moods", (1..100).map { "s$it.webp" }, "stickerverse_reactions", "😂 😎 🤯"),
        Pack("Love & Feelings", "Send a little love", (101..200).map { "s$it.webp" }, "stickerverse_love", "💖 🥰 💌"),
        Pack("Gen-Z Energy", "Big energy. Short replies.", (201..300).map { "s$it.webp" }, "stickerverse_genz", "🔥 ✨ 🚀"),
        Pack("Animated Reactions", "Looping reactions & expressions", (1..6).map { "a$it.webp" }, "stickerverse_animated_reactions", "😂 😎 🤯", true),
        Pack("Animated Gen-Z", "LOL · NO CAP · SLAY · BRUH", (7..12).map { "a$it.webp" }, "stickerverse_animated_genz", "🔥 ✨ 💅", true),
        Pack("Cute Animals & Mascots","Original cute creatures and pet moods",(301..400).map{"s$it.webp"},"stickerverse_animals","🐱 🐼 🐸"),
        Pack("Mood & Emotions","Happy, sad, angry and sleepy moods",(401..500).map{"s$it.webp"},"stickerverse_moods","😭 😍 😡"),
        Pack("Gaming & Anime-inspired","Original gamer and fantasy reactions",(501..600).map{"s$it.webp"},"stickerverse_gaming","🎮 ⚡ 🌟"),
        Pack("Festivals & Celebrations","Birthday and festive greetings",(601..700).map{"s$it.webp"},"stickerverse_celebrate","🎂 🎉 🎊"),
        Pack("Daily Chat & Work","Everyday conversation replies",(701..800).map{"s$it.webp"},"stickerverse_daily","👋 💬 🙌"),
        Pack("Food & Lifestyle","Foodie, coffee and weekend vibes",(801..900).map{"s$it.webp"},"stickerverse_lifestyle","🍕 ☕ 💤"),
        Pack("Pets & Wholesome","Friendship and wholesome moments",(901..1000).map{"s$it.webp"},"stickerverse_wholesome","🐻 💕 🌈"),
    )
    private val favorites = mutableSetOf<String>()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(s: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(this).apply { text = s; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD) }
    private fun rounded(color: Int, radius: Int = 18) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun action(s: String, click: () -> Unit) = text(s, 14f, Color.WHITE, true).apply { gravity = Gravity.CENTER; setPadding(dp(16), dp(14), dp(16), dp(14)); background = rounded(purple); setOnClickListener { click() } }
    private fun page(title: String) = LinearLayout(this).apply { orientation = 1; setPadding(dp(18), dp(22), dp(18), dp(18)); setBackgroundColor(bg); addView(text("STICKERVERSE  ✦", 12f, purple, true)); addView(text(title, 27f, Color.WHITE, true).apply { setPadding(0, dp(8), 0, dp(16)) }) }

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); showHome() }


    private fun animatedDrawable(file: String): android.graphics.drawable.Drawable? {
        if (android.os.Build.VERSION.SDK_INT < 28 || !file.startsWith("a")) return null
        return try {
            val source = android.graphics.ImageDecoder.createSource(assets, "animated/$file")
            android.graphics.ImageDecoder.decodeDrawable(source).also {
                if (it is android.graphics.drawable.AnimatedImageDrawable) it.start()
            }
        } catch (_: Exception) { null }
    }

    private fun stickerTile(file: String): LinearLayout = LinearLayout(this).apply {
        orientation = 1; gravity = Gravity.CENTER; background = rounded(panel, 16); setPadding(dp(5), dp(8), dp(5), dp(7))
        val image = ImageView(this@MainActivity).apply { setImageDrawable(animatedDrawable(file) ?: StickerArt.drawable(this@MainActivity, file)); scaleType = ImageView.ScaleType.FIT_CENTER; contentDescription = StickerArt.title(file) }
        addView(image, LinearLayout.LayoutParams(-1, dp(100)))
        addView(text(StickerArt.title(file), 11f, muted, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(4), 0, 0) })
        setOnClickListener { previewSticker(file) }
    }

    private fun showHome() {
        val root = page("Your vibe. Your stickers.")
        val search = EditText(this).apply { hint = "Search stickers or packs"; setSingleLine(); textSize = 14f; setTextColor(Color.WHITE); setHintTextColor(muted); setPadding(dp(14), 0, dp(14), 0); background = rounded(panel) }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(50)))
        val tabs = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(12), 0, dp(12)) }
        tabs.addView(text("STICKER PACKS", 11f, muted, true), LinearLayout.LayoutParams(0, -2, 1f))
        tabs.addView(text("1,000 ORIGINAL STICKERS", 11f, purple, true))
        root.addView(tabs)
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = 1 }
        packs.forEachIndexed { index, pack ->
            val row = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER_VERTICAL; background = rounded(panel); setPadding(dp(12), dp(12), dp(12), dp(12)) }
            val preview = LinearLayout(this).apply { orientation = 0; gravity = Gravity.CENTER }
            pack.files.take(2).forEach { file -> val im = ImageView(this@MainActivity).apply { setImageDrawable(StickerArt.drawable(this@MainActivity, file)); scaleType = ImageView.ScaleType.FIT_CENTER }; preview.addView(im, LinearLayout.LayoutParams(dp(54), dp(58))) }
            row.addView(preview, LinearLayout.LayoutParams(dp(112), dp(66)))
            val info = LinearLayout(this).apply { orientation = 1; addView(text(pack.name, 14f, Color.WHITE, true)); addView(text("${pack.files.size} stickers · Free", 11f, muted)); addView(text(pack.subtitle, 10f, muted)) }
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(text("VIEW  ›", 12f, purple, true).apply { setPadding(dp(5), dp(10), 0, dp(10)) })
            row.setOnClickListener { showPack(index) }
            val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(10); list.addView(row, lp)
        }
        list.addView(action("♡  My favourites (${favorites.size})") { showFavorites() }, LinearLayout.LayoutParams(-1, -2))
        scroll.addView(list); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(action("＋  Create sticker from photo") { pickImage() })
        setContentView(root)
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, before: Int, count: Int) { for (i in 0 until list.childCount - 1) { val p = packs[i]; list.getChildAt(i).visibility = if (p.name.contains(s.toString(), true) || p.files.any { StickerArt.title(it).contains(s.toString(), true) } || s.isNullOrEmpty()) View.VISIBLE else View.GONE } }
            override fun afterTextChanged(e: android.text.Editable?) {}
        })
    }

    private fun showPack(index: Int) {
        val pack = packs[index]; val root = page(pack.name)
        root.addView(text(pack.subtitle, 13f, muted).apply { setPadding(0, 0, 0, dp(12)) })
        val scroll = ScrollView(this); val grid = GridLayout(this).apply { columnCount = 2 }
        pack.files.forEach { file -> val tile = stickerTile(file); val lp = GridLayout.LayoutParams(); lp.width = 0; lp.height = dp(145); lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); lp.setMargins(dp(4), dp(4), dp(4), dp(4)); grid.addView(tile, lp) }
        scroll.addView(grid); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(action("ADD THIS PACK TO WHATSAPP  ↗") { addToWhatsApp(pack) })
        root.addView(text("WhatsApp will ask you to confirm the pack.", 10f, muted).apply { gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(8)) })
        root.addView(action("← Back to packs") { showHome() }); setContentView(root)
    }

    private fun previewSticker(file: String) {
        val root = page(StickerArt.title(file))
        val img = ImageView(this).apply { setImageDrawable(StickerArt.drawable(this@MainActivity, file)); scaleType = ImageView.ScaleType.FIT_CENTER }
        root.addView(img, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(action(if (favorites.contains(file)) "♥  Remove favourite" else "♡  Add to favourites") { if (!favorites.add(file)) favorites.remove(file); previewSticker(file) })
        root.addView(action("← Back") { showHome() }); setContentView(root)
    }

    private fun showFavorites() {
        val root = page("My favourites")
        if (favorites.isEmpty()) root.addView(text("Tap any sticker and save it with ♡", 14f, muted))
        val grid = GridLayout(this).apply { columnCount = 2 }
        favorites.toList().forEach { file -> val tile = stickerTile(file); val p = GridLayout.LayoutParams(); p.width = 0; p.height = dp(145); p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); p.setMargins(dp(4), dp(4), dp(4), dp(4)); grid.addView(tile, p) }
        root.addView(ScrollView(this).apply { addView(grid) }, LinearLayout.LayoutParams(-1, 0, 1f)); root.addView(action("← Back") { showHome() }); setContentView(root)
    }

    private fun addToWhatsApp(pack: Pack) {
        try { val intent = Intent("com.whatsapp.intent.action.ENABLE_STICKER_PACK").apply { putExtra("sticker_pack_id", pack.id); putExtra("sticker_pack_authority", "com.ved.stickerverse.stickercontentprovider"); putExtra("sticker_pack_name", pack.name) }; startActivity(intent) }
        catch (_: Exception) { Toast.makeText(this, "WhatsApp not found. Install or update WhatsApp.", Toast.LENGTH_LONG).show() }
    }
    private fun pickImage() { startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }, 42) }
    @Deprecated("Deprecated Android callback") override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) { super.onActivityResult(requestCode, resultCode, data); if (requestCode == 42 && resultCode == RESULT_OK && data?.data != null) Toast.makeText(this, "Photo selected. Sticker editor is not included in this build yet.", Toast.LENGTH_LONG).show() }
    data class Pack(val name: String, val subtitle: String, val files: List<String>, val id: String, val emojis: String, val animated: Boolean = false)
}
