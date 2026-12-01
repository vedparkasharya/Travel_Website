package com.ved.stickerverse

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileNotFoundException

class StickerContentProvider : ContentProvider() {
    private data class Pack(val id: String, val name: String, val files: List<String>, val emojis: List<String>)
    private val packs = listOf(
        Pack("stickerverse_reactions", "StickerVerse Reactions", (1..8).map { "s$it.webp" }, listOf("😂", "😎", "🤯")),
        Pack("stickerverse_love", "Love & Feelings", (9..16).map { "s$it.webp" }, listOf("💖", "🥰", "💌")),
        Pack("stickerverse_genz", "Gen-Z Energy", (17..24).map { "s$it.webp" }, listOf("🔥", "✨", "🚀"))
    )
    override fun onCreate() = true
    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor {
        val path = uri.pathSegments
        if (path.firstOrNull() == "metadata") {
            val cursor = MatrixCursor(arrayOf("sticker_pack_identifier", "sticker_pack_name", "sticker_pack_publisher", "sticker_pack_icon", "android_play_store_link", "ios_app_store_link", "publisher_email", "publisher_website", "privacy_policy_website", "license_agreement_website", "image_data_version", "avoid_cache", "animated_sticker_pack"))
            val selected = if (path.size > 1) packs.filter { it.id == path[1] } else packs
            selected.forEach { cursor.addRow(arrayOf(it.id, it.name, "Ved Prakash Arya", "tray.webp", "", "", "", "", "", "", "2", 0, 0)) }
            return cursor
        }
        if (path.firstOrNull() == "stickers") {
            val pack = packs.firstOrNull { it.id == path.getOrNull(1) } ?: throw IllegalArgumentException("Unknown sticker pack")
            return MatrixCursor(arrayOf("sticker_file_name", "sticker_emoji")).apply { pack.files.forEachIndexed { i, file -> addRow(arrayOf(file, pack.emojis[i % pack.emojis.size])) } }
        }
        throw IllegalArgumentException("Unknown URI: $uri")
    }
    override fun getType(uri: Uri) = "image/webp"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val fileName = uri.lastPathSegment ?: throw FileNotFoundException()
        if (fileName != "tray.webp" && packs.none { it.files.contains(fileName) }) throw FileNotFoundException(fileName)
        val cache = if (fileName == "tray.webp") File(context!!.cacheDir, fileName).also { target ->
            if (!target.exists()) {
                val bitmap = android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                val paint = android.graphics.Paint(3).apply { color = 0xff896fff.toInt() }
                canvas.drawRoundRect(android.graphics.RectF(4f, 4f, 92f, 92f), 24f, 24f, paint)
                paint.color = android.graphics.Color.WHITE; paint.textSize = 58f; paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
                canvas.drawText("S", 23f, 68f, paint)
                target.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.WEBP, 90, it) }
            }
        } else StickerArt.writeWebp(context!!, fileName)
        return ParcelFileDescriptor.open(cache, ParcelFileDescriptor.MODE_READ_ONLY)
    }
}
