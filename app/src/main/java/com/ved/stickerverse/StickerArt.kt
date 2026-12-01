package com.ved.stickerverse

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable

/** Original illustrated mascot stickers. Transparent canvas + white die-cut outline. */
object StickerArt {
    val words = listOf("LOL","OMG","BRUH","YAY","NOPE","LOVE","HUGS","MISS U","XOXO","THANKS","SORRY","BYE","HEY","SLAY","MOOD","VIBE","FIRE","ICONIC","SUS","ATE","PERIOD","BESTIE","WOW","OOF","HAPPY","SAD","ANGRY","SLEEPY","HUNGRY","COOL","NICE","YES","NO","PLEASE","THANK U","GOOD NIGHT","GOOD MORNING","LET'S GO","WIN","GG","CRYING","SHOCKED","EXCITED","CHILL","BUSY","BRB","ADORBS","LEGEND")
    private val colors = intArrayOf(0xff7053ff.toInt(),0xffffa637.toInt(),0xffff5375.toInt(),0xff37b8ff.toInt(),0xffff5bbe.toInt(),0xff5a627d.toInt(),0xffff4182.toInt(),0xffff7da5.toInt(),0xff8263ff.toInt(),0xffff4b8c.toInt(),0xff26be91.toInt(),0xff5a9bff.toInt(),0xff9669ff.toInt(),0xffffa532.toInt(),0xff555ab4.toInt(),0xffffb241.toInt(),0xffff5f2d.toInt(),0xffff4ba5.toInt(),0xff5a6eff.toInt(),0xff37beb9.toInt(),0xffff8737.toInt(),0xff2dbe7d.toInt(),0xff5096dc.toInt(),0xfff54646.toInt())
    fun fileIndex(file: String) = ((file.removePrefix("s").removeSuffix(".webp").toIntOrNull() ?: 1).coerceIn(1,1000)-1)
    fun title(file: String): String { val i=fileIndex(file); return words[i%words.size] + if(i>=words.size) " ${i/words.size+1}" else "" }
    private fun paint(color:Int, style:Paint.Style=Paint.Style.FILL, stroke:Float=0f)=Paint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;this.style=style;strokeWidth=stroke;strokeJoin=Paint.Join.ROUND;strokeCap=Paint.Cap.ROUND}
    fun render(file:String,size:Int=512):Bitmap {
        val i=fileIndex(file); val bmp=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888)
        val c=Canvas(bmp); c.scale(size/512f,size/512f)
        val accent=colors[i]
        val body=when(i%6){0->0xffffd36e.toInt();1->0xffb8f0df.toInt();2->0xffffb6cf.toInt();3->0xffb9d9ff.toInt();4->0xffd6c1ff.toInt();else->0xffffc58f.toInt()}
        // soft sticker shadow, then a white die-cut silhouette
        val shadow=paint(0x55000000); shadow.setShadowLayer(18f,0f,12f,0x55000000)
        c.drawCircle(256f,252f,174f,shadow)
        c.drawCircle(256f,245f,174f,paint(Color.WHITE))
        c.drawCircle(256f,238f,163f,paint(body))
        // ears / tiny horns vary by mascot
        when(i%4){
            0->{c.drawCircle(145f,116f,47f,paint(Color.WHITE));c.drawCircle(145f,116f,37f,paint(body));c.drawCircle(367f,116f,47f,paint(Color.WHITE));c.drawCircle(367f,116f,37f,paint(body))}
            1->{val p=Path().apply{moveTo(150f,125f);lineTo(132f,40f);lineTo(220f,104f);close()};c.drawPath(p,paint(Color.WHITE));c.save();c.translate(0f,0f);c.drawPath(p,paint(body));c.restore();val q=Path().apply{moveTo(362f,125f);lineTo(380f,40f);lineTo(292f,104f);close()};c.drawPath(q,paint(Color.WHITE));c.drawPath(q,paint(body))}
            2->{c.drawRoundRect(RectF(92f,190f,420f,390f),95f,95f,paint(Color.WHITE));c.drawRoundRect(RectF(102f,200f,410f,380f),88f,88f,paint(body))}
            else->{c.drawCircle(128f,142f,28f,paint(Color.WHITE));c.drawCircle(384f,142f,28f,paint(Color.WHITE));c.drawCircle(128f,142f,20f,paint(body));c.drawCircle(384f,142f,20f,paint(body))}
        }
        // expressive eyes
        val eye=paint(0xff29243c.toInt())
        if(i%5==1){c.drawArc(RectF(160f,190f,222f,248f),190f,160f,false,paint(0xff29243c.toInt(),Paint.Style.STROKE,12f));c.drawArc(RectF(290f,190f,352f,248f),190f,160f,false,paint(0xff29243c.toInt(),Paint.Style.STROKE,12f))}
        else {c.drawOval(RectF(171f,190f,211f,252f),eye);c.drawOval(RectF(301f,190f,341f,252f),eye);c.drawCircle(184f,207f,9f,paint(Color.WHITE));c.drawCircle(314f,207f,9f,paint(Color.WHITE))}
        // cheeks
        c.drawOval(RectF(118f,266f,174f,294f),paint(0x55ff5c91));c.drawOval(RectF(338f,266f,394f,294f),paint(0x55ff5c91))
        // mouth expression
        when(i%4){
            0->c.drawOval(RectF(224f,270f,288f,324f),paint(0xff29243c.toInt()))
            1->c.drawArc(RectF(210f,260f,302f,338f),15f,150f,false,paint(0xff29243c.toInt(),Paint.Style.STROKE,13f))
            2->{c.drawCircle(256f,300f,22f,paint(0xff29243c.toInt()));c.drawCircle(256f,307f,10f,paint(0xffff668d.toInt()))}
            else->c.drawLine(226f,302f,286f,302f,paint(0xff29243c.toInt(),Paint.Style.STROKE,12f))
        }
        // themed accessory accents
        when(i%6){
            0->{c.drawRoundRect(RectF(150f,76f,362f,142f),22f,22f,paint(0xff29243c.toInt()));c.drawRoundRect(RectF(158f,83f,354f,134f),18f,18f,paint(accent))}
            1->{c.drawPath(Path().apply{moveTo(256f,55f);lineTo(275f,91f);lineTo(315f,97f);lineTo(285f,124f);lineTo(292f,164f);lineTo(256f,144f);lineTo(220f,164f);lineTo(227f,124f);lineTo(197f,97f);lineTo(237f,91f);close()},paint(accent))}
            2->{c.drawCircle(256f,72f,25f,paint(accent));c.drawCircle(256f,72f,12f,paint(Color.WHITE))}
            3->{c.drawRoundRect(RectF(178f,345f,334f,405f),20f,20f,paint(accent));c.drawRoundRect(RectF(190f,354f,322f,395f),14f,14f,paint(Color.WHITE))}
            4->{c.drawCircle(96f,238f,17f,paint(accent));c.drawCircle(416f,238f,17f,paint(accent))}
            else->{c.drawPath(Path().apply{moveTo(380f,72f);lineTo(393f,103f);lineTo(426f,116f);lineTo(393f,129f);lineTo(380f,162f);lineTo(367f,129f);lineTo(334f,116f);lineTo(367f,103f);close()},paint(accent))}
        }
        return bmp
    }
    fun writeWebp(context:Context,file:String):java.io.File { val target=java.io.File(context.cacheDir,file); if(!target.exists()) target.outputStream().use{render(file).compress(Bitmap.CompressFormat.WEBP,90,it)}; return target }
    fun drawable(context:Context,file:String)=BitmapDrawable(context.resources,render(file,256))
}
