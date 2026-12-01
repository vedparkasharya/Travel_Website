package com.ved.stickerverse
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.FileNotFoundException
class StickerContentProvider:ContentProvider(){
 override fun onCreate()=true
 override fun query(uri:Uri,projection:Array<out String>?,selection:String?,selectionArgs:Array<out String>?,sortOrder:String?):Cursor=if(uri.pathSegments.firstOrNull()=="metadata")MatrixCursor(arrayOf("sticker_pack_identifier","sticker_pack_name","sticker_pack_publisher","sticker_pack_icon","android_play_store_link","ios_app_store_link","publisher_email","publisher_website","privacy_policy_website","license_agreement_website","image_data_version","avoid_cache","animated_sticker_pack")).apply{addRow(arrayOf("stickerverse_happy","StickerVerse Vibes","Ved Prakash Arya","tray.webp","","","","","","","1",0,0))}else MatrixCursor(arrayOf("sticker_file_name","sticker_emoji")).apply{listOf("s1.webp","s2.webp","s3.webp","s4.webp","s5.webp","s6.webp").forEach{addRow(arrayOf(it,"😀"))}}
 override fun getType(uri:Uri)="image/webp";override fun insert(uri:Uri,values:ContentValues?):Uri?=null;override fun delete(uri:Uri,selection:String?,selectionArgs:Array<out String>?)=0;override fun update(uri:Uri,values:ContentValues?,selection:String?,selectionArgs:Array<out String>?)=0
 override fun openFile(uri:Uri,mode:String):ParcelFileDescriptor{val n=uri.lastPathSegment?:throw FileNotFoundException();val f=java.io.File(context!!.cacheDir,n);if(!f.exists())context!!.assets.open("stickers/$n").use{input->f.outputStream().use{input.copyTo(it)}};return ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY)}
}
