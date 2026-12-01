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
    private data class Pack(val id:String,val name:String,val start:Int,val end:Int,val emojis:List<String>)
    private val packs=listOf(
        Pack("stickerverse_funny","Funny & Meme Reactions",1,100,listOf("😂","🤣","😭")),
        Pack("stickerverse_love","Love & Couple",101,200,listOf("💖","🥰","💌")),
        Pack("stickerverse_genz","Gen-Z Slang & Attitude",201,300,listOf("🔥","💅","✨")),
        Pack("stickerverse_animals","Cute Animals & Mascots",301,400,listOf("🐱","🐼","🐸")),
        Pack("stickerverse_moods","Mood & Emotions",401,500,listOf("😭","😍","😡")),
        Pack("stickerverse_gaming","Gaming & Anime-inspired",501,600,listOf("🎮","⚡","🌟")),
        Pack("stickerverse_celebrate","Festivals & Celebrations",601,700,listOf("🎂","🎉","🎊")),
        Pack("stickerverse_daily","Daily Chat & Work",701,800,listOf("👋","💬","🙌")),
        Pack("stickerverse_lifestyle","Food & Lifestyle",801,900,listOf("🍕","☕","💤")),
        Pack("stickerverse_wholesome","Pets & Wholesome",901,1000,listOf("🐻","💕","🌈"))
    )
    override fun onCreate()=true
    override fun query(uri:Uri,projection:Array<out String>?,selection:String?,selectionArgs:Array<out String>?,sortOrder:String?):Cursor {
        val path=uri.pathSegments
        if(path.firstOrNull()=="metadata"){
            val c=MatrixCursor(arrayOf("sticker_pack_identifier","sticker_pack_name","sticker_pack_publisher","sticker_pack_icon","android_play_store_link","ios_app_store_link","publisher_email","publisher_website","privacy_policy_website","license_agreement_website","image_data_version","avoid_cache","animated_sticker_pack"))
            val selected=if(path.size>1)packs.filter{it.id==path[1]} else packs
            selected.forEach{c.addRow(arrayOf(it.id,it.name,"Ved Prakash Arya","tray.webp","","","","","","","3",0,0))}
            return c
        }
        if(path.firstOrNull()=="stickers"){
            val p=packs.firstOrNull{it.id==path.getOrNull(1)}?:throw IllegalArgumentException("Unknown sticker pack")
            return MatrixCursor(arrayOf("sticker_file_name","sticker_emoji")).apply{(p.start..p.end).forEachIndexed{i,n->addRow(arrayOf("s$n.webp",p.emojis[i%p.emojis.size]))}}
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
            if(file!="tray.webp"&&!file.matches(Regex("s([1-9][0-9]{0,2}|1000)\\.webp")))throw FileNotFoundException(file)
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
