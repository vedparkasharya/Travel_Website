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
    private data class Pack(val id:String,val name:String,val files:List<String>,val emojis:List<String>,val animated:Boolean=false)
    private val packs = listOf(
        Pack("stickerverse_reactions","StickerVerse Reactions",(1..8).map{"s$it.webp"},listOf("😂","😎","🤯")),
        Pack("stickerverse_love","Love & Feelings",(9..16).map{"s$it.webp"},listOf("💖","🥰","💌")),
        Pack("stickerverse_genz","Gen-Z Energy",(17..24).map{"s$it.webp"},listOf("🔥","✨","🚀")),
        Pack("stickerverse_animated_reactions","Animated Reactions",(1..6).map{"a$it.webp"},listOf("😂","😎","🤯"),true),
        Pack("stickerverse_animated_genz","Animated Gen-Z",(7..12).map{"a$it.webp"},listOf("🔥","✨","💅"),true)
    )
    override fun onCreate()=true
    override fun query(uri:Uri,projection:Array<out String>?,selection:String?,selectionArgs:Array<out String>?,sortOrder:String?):Cursor {
        val path=uri.pathSegments
        if(path.firstOrNull()=="metadata"){
            val c=MatrixCursor(arrayOf("sticker_pack_identifier","sticker_pack_name","sticker_pack_publisher","sticker_pack_icon","android_play_store_link","ios_app_store_link","publisher_email","publisher_website","privacy_policy_website","license_agreement_website","image_data_version","avoid_cache","animated_sticker_pack"))
            val selected=if(path.size>1)packs.filter{it.id==path[1]} else packs
            selected.forEach{c.addRow(arrayOf(it.id,it.name,"Ved Prakash Arya","tray.webp","","","","","","","3",0,if(it.animated)1 else 0))}
            return c
        }
        if(path.firstOrNull()=="stickers"){
            val p=packs.firstOrNull{it.id==path.getOrNull(1)}?:throw IllegalArgumentException("Unknown sticker pack")
            return MatrixCursor(arrayOf("sticker_file_name","sticker_emoji")).apply{p.files.forEachIndexed{i,f->addRow(arrayOf(f,p.emojis[i%p.emojis.size]))}}
        }
        throw IllegalArgumentException("Unknown URI: $uri")
    }
    override fun getType(uri:Uri)="image/webp"
    override fun insert(uri:Uri,values:ContentValues?):Uri?=null
    override fun delete(uri:Uri,selection:String?,selectionArgs:Array<out String>?)=0
    override fun update(uri:Uri,values:ContentValues?,selection:String?,selectionArgs:Array<out String>?)=0
    override fun openFile(uri:Uri,mode:String):ParcelFileDescriptor{
        val file=uri.lastPathSegment?:throw FileNotFoundException()
        val animated=packs.firstOrNull{it.animated&&it.files.contains(file)}
        val target=if(animated!=null){
            val out=File(context!!.cacheDir,file)
            if(!out.exists()) context!!.assets.open("animated/$file").use{input->out.outputStream().use{input.copyTo(it)}}
            out
        } else {
            if(file!="tray.webp"&&packs.none{!it.animated&&it.files.contains(file)})throw FileNotFoundException(file)
            if(file=="tray.webp") File(context!!.cacheDir,file).also{f->if(!f.exists()){
                val b=android.graphics.Bitmap.createBitmap(96,96,android.graphics.Bitmap.Config.ARGB_8888)
                val c=android.graphics.Canvas(b);val p=android.graphics.Paint(3).apply{color=0xff896fff.toInt()}
                c.drawRoundRect(android.graphics.RectF(4f,4f,92f,92f),24f,24f,p);p.color=android.graphics.Color.WHITE;p.textSize=58f;p.typeface=android.graphics.Typeface.DEFAULT_BOLD;c.drawText("S",23f,68f,p)
                f.outputStream().use{b.compress(android.graphics.Bitmap.CompressFormat.WEBP,90,it)}
            }} else StickerArt.writeWebp(context!!,file)
        }
        return ParcelFileDescriptor.open(target,ParcelFileDescriptor.MODE_READ_ONLY)
    }
}
