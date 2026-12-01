package com.ved.stickerverse
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
class MainActivity:Activity(){
 private val bg=Color.rgb(16,17,29);private val card=Color.rgb(31,32,49);private val purple=Color.rgb(137,111,255)
 private val names=listOf("Happy Vibes","Love & Hearts","Mood Pack","Daily Reactions");private val faces=listOf("😎","😂","🥰","🔥","😭","✨","💖","🙌","🤝","🥳","😴","🤯")
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun label(s:String,z:Float,c:Int=Color.WHITE,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)setTypeface(null,Typeface.BOLD)}
 private fun button(s:String,act:()->Unit)=label(s,14f,Color.WHITE,true).apply{gravity=Gravity.CENTER;setPadding(dp(16),dp(13),dp(16),dp(13));setBackgroundColor(purple);setOnClickListener{act()}}
 private fun base(t:String)=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(22),dp(20),dp(16));setBackgroundColor(bg);addView(label("STICKERVERSE ✦",12f,purple,true));addView(label(t,27f,Color.WHITE,true).apply{setPadding(0,dp(8),0,dp(16))})}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);showHome()}
 private fun showHome(){val root=base("Your vibe. Your stickers.");val search=EditText(this).apply{hint="Search stickers & packs";setSingleLine();setTextColor(-1);setHintTextColor(0xffaaaabd.toInt());setPadding(dp(14),0,dp(14),0);setBackgroundColor(card)};root.addView(search,LinearLayout.LayoutParams(-1,dp(48)));root.addView(label("TRENDING PACKS",12f,0xffaaaabd.toInt(),true).apply{setPadding(0,dp(22),0,dp(10))});val scroll=ScrollView(this);val content=LinearLayout(this).apply{orientation=1};names.forEachIndexed{i,n->val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(14),dp(14),dp(14));setBackgroundColor(card)};row.addView(label(listOf("😎 😂 🔥 💯","💖 🥰 💌 💘","😭 🤯 😴 🙃","🙌 🤝 ✨ 🥳")[i],24f),LinearLayout.LayoutParams(0,dp(62),1f));val info=LinearLayout(this).apply{orientation=1;addView(label(n,16f,Color.WHITE,true));addView(label("6 stickers · Free",12f,0xffaaaabd.toInt()))};row.addView(info,LinearLayout.LayoutParams(0,-2,1.2f));row.addView(button("VIEW ›"){showPack(i)});val p=LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);content.addView(row,p)};scroll.addView(content);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));root.addView(button("＋ Create your own sticker"){pickImage()});setContentView(root);search.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,st:Int,c:Int,a:Int){};override fun onTextChanged(s:CharSequence?,st:Int,b:Int,c:Int){for(i in 0 until content.childCount){val v=content.getChildAt(i);v.visibility=if(names[i].contains(s.toString(),true)||s.isNullOrEmpty())View.VISIBLE else View.GONE}};override fun afterTextChanged(e:android.text.Editable?){} })}
 private fun showPack(i:Int){val root=base(names[i]);root.addView(label("A little pack of big feelings ✨",14f,0xffaaaabd.toInt()));val grid=GridLayout(this).apply{columnCount=3};faces.take(if(i==0)12 else 6).forEach{f->val tile=TextView(this).apply{text=f;textSize=42f;gravity=Gravity.CENTER;setBackgroundColor(card);setPadding(0,dp(16),0,dp(16))};val p=GridLayout.LayoutParams();p.width=0;p.height=dp(104);p.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);p.setMargins(dp(4),dp(4),dp(4),dp(4));grid.addView(tile,p)};root.addView(grid,LinearLayout.LayoutParams(-1,0,1f));root.addView(button("ADD PACK TO WHATSAPP ↗"){addToWhatsApp()});root.addView(button("← Back to packs"){showHome()});setContentView(root)}
 private fun addToWhatsApp(){try{val i=Intent("com.whatsapp.intent.action.ENABLE_STICKER_PACK");i.putExtra("sticker_pack_id","stickerverse_happy");i.putExtra("sticker_pack_authority","com.ved.stickerverse.stickercontentprovider");i.putExtra("sticker_pack_name","StickerVerse Vibes");startActivity(i)}catch(e:Exception){Toast.makeText(this,"WhatsApp not found. Install WhatsApp first.",Toast.LENGTH_LONG).show()}}
 private fun pickImage(){startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).apply{type="image/*"},42)}
 @Deprecated("Deprecated") override fun onActivityResult(r:Int,c:Int,d:Intent?){super.onActivityResult(r,c,d);if(r==42&&c==RESULT_OK&&d?.data!=null)Toast.makeText(this,"Image selected; editor not implemented yet.",Toast.LENGTH_LONG).show()}
}
