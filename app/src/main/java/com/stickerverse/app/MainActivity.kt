package com.stickerverse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Pack(val name:String,val desc:String,val theme:Int,val colors:List<Color>)
val stickerPacks=listOf(
 Pack("Fantasy Kingdom","Dragons • knights • magic",0,listOf(Color(0xFF44215F),Color(0xFFB44B53))),
 Pack("Cosmic Weirdos","Aliens • ghosts • reactions",1,listOf(Color(0xFF172A46),Color(0xFF526B91))),
 Pack("Heist Crew","Clever plans • panic",2,listOf(Color(0xFF8F202E),Color(0xFFE2A13A))),
 Pack("Gothic Academia","Dark humour • midnight",3,listOf(Color(0xFF25212C),Color(0xFF735C7B))),
 Pack("Survival Mode","Plot twists • shocked faces",4,listOf(Color(0xFF17675D),Color(0xFF8EBE9B))),
 Pack("Crime Lab","Big brain • bad decisions",5,listOf(Color(0xFF5A6B2C),Color(0xFFD5B84B))),
 Pack("Hero Energy","Original heroes • savage replies",6,listOf(Color(0xFF263C82),Color(0xFFB34B9C))),
 Pack("Wizard School","Spells • magical fails",7,listOf(Color(0xFF3E286F),Color(0xFFB38BCB))),
 Pack("Coffee Buddies","Cute food • friendship",8,listOf(Color(0xFF75472D),Color(0xFFD49A61))),
 Pack("Anime Vibes","Chibi moods • power-ups",9,listOf(Color(0xFF9C4778),Color(0xFFF0A6C7)))
)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{StickerVerseApp()}}}

@Composable fun StickerArt(index:Int,theme:Int,modifier:Modifier=Modifier){
 val colors=listOf(Color(0xFF9C65DB),Color(0xFFFFB95E),Color(0xFF62CDBB),Color(0xFF79C7E8),Color(0xFFE987B7))
 val color=colors[(index+theme)%colors.size]
 Canvas(modifier){
  val cx=size.width/2; val cy=size.height/2; val r=minOf(size.width,size.height)*.32f
  val shape=index%4
  val p=Path().apply{
   when(shape){
    0->addOval(Rect(cx-r,cy-r*.82f,cx+r,cy+r*.82f))
    1->{moveTo(cx-r,cy+r*.7f);lineTo(cx-r,cy-r*.1f);quadraticTo(cx-r,cy-r,cx,cy-r);quadraticTo(cx+r,cy-r,cx+r,cy-r*.1f);lineTo(cx+r,cy+r*.7f);quadraticTo(cx,cy+r*1.05f,cx-r,cy+r*.7f);close()}
    2->{moveTo(cx-r,cy-r*.1f);lineTo(cx-r*1.05f,cy-r*1.2f);lineTo(cx-r*.2f,cy-r*.65f);quadraticTo(cx,cy-r,cx+r*.2f,cy-r*.65f);lineTo(cx+r*1.05f,cy-r*1.2f);lineTo(cx+r,cy-r*.1f);lineTo(cx+r*.8f,cy+r*.7f);quadraticTo(cx,cy+r,cx-r*.8f,cy+r*.7f);close()}
    else->addRoundRect(androidx.compose.ui.geometry.RoundRect(Rect(cx-r,cy-r,cx+r,cy+r),androidx.compose.ui.geometry.CornerRadius(r*.35f)))
   }
  }
  drawPath(p,Color.White,style=androidx.compose.ui.graphics.drawscope.Stroke(width=r*.22f,join=PathJoin.Round))
  drawPath(p,color)
  if(shape==0||shape==2){drawCircle(Color.White,r*.2f,Offset(cx-r*.72f,cy-r*.68f));drawCircle(Color.White,r*.2f,Offset(cx+r*.72f,cy-r*.68f))}
  val dark=Color(0xFF29243A)
  drawCircle(dark,r*.075f,Offset(cx-r*.32f,cy-r*.08f));drawCircle(dark,r*.075f,Offset(cx+r*.32f,cy-r*.08f))
  drawCircle(Color(0xFFFF91A7),r*.1f,Offset(cx-r*.55f,cy+r*.16f));drawCircle(Color(0xFFFF91A7),r*.1f,Offset(cx+r*.55f,cy+r*.16f))
  val smile=Path().apply{moveTo(cx-r*.17f,cy+r*.24f);quadraticTo(cx,cy+r*.42f,cx+r*.17f,cy+r*.24f)}
  drawPath(smile,dark,style=androidx.compose.ui.graphics.drawscope.Stroke(width=r*.06f,cap=StrokeCap.Round))
  drawCircle(Color.White,r*.05f,Offset(cx+r*.9f,cy-r*.75f))
 }
}

@Composable fun StickerVerseApp(){
 var query by remember{mutableStateOf("")};var filter by remember{mutableStateOf("All")};var active by remember{mutableStateOf<Pack?>(null)}
 val shown=stickerPacks.filter{it.name.contains(query,true)||it.desc.contains(query,true)}.filter{filter=="All"||(filter=="Fantasy"&&it.theme in listOf(0,7))||(filter=="Series"&&it.theme in 1..6)||(filter=="Anime"&&it.theme==9)}
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFFF79A8))){
  if(active!=null){
   val pack=active!!
   Column(Modifier.fillMaxSize().background(Color(0xFF101014)).padding(18.dp)){
    Text("‹  BACK TO PACKS",color=Color(0xFFFF79A8),fontWeight=FontWeight.Bold,modifier=Modifier.clickable{active=null})
    Spacer(Modifier.height(12.dp));Text(pack.name,color=Color.White,fontSize=26.sp,fontWeight=FontWeight.ExtraBold)
    Text("Sticker artwork preview",color=Color.LightGray,fontSize=12.sp)
    Spacer(Modifier.height(16.dp))
    LazyVerticalGrid(columns=GridCells.Fixed(3),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
     items(24){i->Box(Modifier.aspectRatio(1f).background(Color(0xFF24232D),RoundedCornerShape(16.dp)).padding(4.dp),contentAlignment=Alignment.Center){StickerArt(i,pack.theme,Modifier.fillMaxSize())}}
    }
   }
  }else{
   Column(Modifier.fillMaxSize().background(Color(0xFF101014)).padding(horizontal=18.dp)){
    Spacer(Modifier.height(22.dp));Text("STICKERVERSE",color=Color(0xFFFF79A8),fontSize=13.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp)
    Text("Your chat. Your universe.",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
    Text("Original illustrated sticker collections",color=Color.LightGray,fontSize=13.sp)
    Spacer(Modifier.height(16.dp))
    OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Search sticker packs…")},shape=RoundedCornerShape(18.dp))
    Spacer(Modifier.height(10.dp));Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("All","Series","Fantasy","Anime").forEach{FilterChip(selected=filter==it,onClick={filter=it},label={Text(it)})}}
    Spacer(Modifier.height(12.dp));Text("Explore sticker packs",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    LazyVerticalGrid(columns=GridCells.Fixed(2),contentPadding=PaddingValues(bottom=24.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
     items(shown){pack->Column(Modifier.fillMaxWidth().background(Brush.linearGradient(pack.colors),RoundedCornerShape(22.dp)).clickable{active=pack}.padding(12.dp)){
      Row(horizontalArrangement=Arrangement.spacedBy(2.dp)){repeat(3){i->Box(Modifier.weight(1f).height(84.dp),contentAlignment=Alignment.Center){StickerArt(i,pack.theme,Modifier.fillMaxSize())}}}
      Spacer(Modifier.height(8.dp));Text(pack.name,color=Color.White,fontWeight=FontWeight.Bold,fontSize=15.sp);Text(pack.desc,color=Color.White.copy(alpha=.85f),fontSize=10.sp)
      Spacer(Modifier.height(9.dp));Text("24 sticker previews     Open  ›",color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold)
     }}
    }
   }
  }
 }
}
