package com.ved.stickerverse

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable

object StickerArt {
    val words = listOf("COOL","LOL","OMG","BRUH","YAY","NOPE","LOVE","HUGS","MISS U","XOXO","THANKS","SORRY","BYE","HEY","GOOD NIGHT","GOOD MORNING","FIRE","SLAY","MOOD","VIBE","LETS GO","WIN","SAD","ANGRY")
    private val colors = intArrayOf(0xff7053ff.toInt(),0xffffa637.toInt(),0xffff5375.toInt(),0xff37b8ff.toInt(),0xffff5bbe.toInt(),0xff5a627d.toInt(),0xffff4182.toInt(),0xffff7da5.toInt(),0xff8263ff.toInt(),0xffff4b8c.toInt(),0xff26be91.toInt(),0xff5a9bff.toInt(),0xff9669ff.toInt(),0xffffa532.toInt(),0xff555ab4.toInt(),0xffffb241.toInt(),0xffff5f2d.toInt(),0xffff4ba5.toInt(),0xff5a6eff.toInt(),0xff37beb9.toInt(),0xffff8737.toInt(),0xff2dbe7d.toInt(),0xff5096dc.toInt(),0xfff54646.toInt())
    fun fileIndex(file: String) = ((file.removePrefix("s").removeSuffix(".webp").toIntOrNull() ?: 1).coerceIn(1,24)-1)
    fun title(file: String) = words[fileIndex(file)]
    fun render(file: String, size: Int = 512): Bitmap {
        val i=fileIndex(file); val bitmap=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888); val canvas=Canvas(bitmap)
        canvas.save(); canvas.scale(size/512f,size/512f)
        val badge=RectF(44f,138f,468f,378f)
        val shadow=Paint(3).apply{color=0x44000000;setShadowLayer(12f,0f,10f,0x66000000)}
        canvas.drawRoundRect(badge,86f,86f,shadow)
        val fill=Paint(3).apply{color=colors[i]};canvas.drawRoundRect(badge,86f,86f,fill)
        val outline=Paint(3).apply{color=Color.WHITE;style=Paint.Style.STROKE;strokeWidth=17f};canvas.drawRoundRect(badge,86f,86f,outline)
        val sparkle=Paint(3).apply{color=Color.WHITE};canvas.drawCircle(83f,112f,13f,sparkle);canvas.drawCircle(434f,406f,11f,sparkle);canvas.drawCircle(426f,108f,7f,sparkle)
        val word=words[i];val p=Paint(3).apply{color=Color.WHITE;textAlign=Paint.Align.CENTER;typeface=Typeface.create("sans-serif-black",Typeface.BOLD);textSize=when{word.length<=4->82f;word.length<=7->66f;word.length<=10->48f;else->39f};setShadowLayer(2f,2f,3f,0xff302050.toInt())}
        canvas.drawText(word,256f,280f-(p.ascent()+p.descent())/2f,p);canvas.restore();return bitmap
    }
    fun writeWebp(context:Context,file:String):java.io.File{val target=java.io.File(context.cacheDir,file);if(!target.exists())target.outputStream().use{render(file).compress(Bitmap.CompressFormat.WEBP,88,it)};return target}
    fun drawable(context:Context,file:String)=BitmapDrawable(context.resources,render(file,256))
}
