package com.stickerverse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StickerPack(val title:String,val subtitle:String,val emoji:String,val count:Int,val colors:List<Color>)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); setContent { StickerVerseApp() } }
}

@Composable fun StickerVerseApp() {
 val packs = listOf(
  StickerPack("Fantasy Kingdom","Dragons • crowns • chaos","🐉",24,listOf(Color(0xFF44215F),Color(0xFFB44B53))),
  StickerPack("Upside Down","Mystery • strange moods","👾",20,listOf(Color(0xFF172A46),Color(0xFF526B91))),
  StickerPack("Heist Crew","Clever plans • panic","🎭",18,listOf(Color(0xFF8F202E),Color(0xFFE2A13A))),
  StickerPack("Gothic Academia","Deadpan • dark humour","🖤",20,listOf(Color(0xFF25212C),Color(0xFF735C7B))),
  StickerPack("Survival Mode","Plot twists • shocked faces","🔺",18,listOf(Color(0xFF17675D),Color(0xFF8EBE9B))),
  StickerPack("Crime Lab","Big brain • bad decisions","🧪",20,listOf(Color(0xFF5A6B2C),Color(0xFFD5B84B))),
  StickerPack("Super Chaos","Hero energy • savage replies","⚡",24,listOf(Color(0xFF263C82),Color(0xFFB34B9C))),
  StickerPack("Wizard School","Spells • magic fails","🪄",20,listOf(Color(0xFF3E286F),Color(0xFFB38BCB))),
  StickerPack("Coffee Buddies","Friendship • sitcom moments","☕",20,listOf(Color(0xFF75472D),Color(0xFFD49A61))),
  StickerPack("Anime Worlds","Power-ups • friendship","🌸",24,listOf(Color(0xFF9C4778),Color(0xFFF0A6C7)))
 )
 var query by remember { mutableStateOf("") }
 var selected by remember { mutableStateOf("All") }
 val filtered = packs.filter { it.title.contains(query,true) || it.subtitle.contains(query,true) }.filter { selected=="All" || (selected=="Fantasy" && it.title.contains("Fantasy")) || (selected=="Series" && it.title!="Anime Worlds") || (selected=="Anime" && it.title.contains("Anime")) }
 MaterialTheme(colorScheme=darkColorScheme(background=Color(0xFF101014),surface=Color(0xFF1C1B22),primary=Color(0xFFFF6B9D))) {
  Column(Modifier.fillMaxSize().background(Color(0xFF101014)).padding(horizontal=18.dp)) {
   Spacer(Modifier.height(22.dp))
   Text("STICKERVERSE",color=Color(0xFFFF79A8),fontSize=13.sp,fontWeight=FontWeight.Black,letterSpacing=3.sp)
   Text("Your chat. Your universe.",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
   Text("Discover expressive sticker worlds",color=Color.LightGray,fontSize=13.sp)
   Spacer(Modifier.height(18.dp))
   OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Search sticker packs…",color=Color.Gray)},shape=RoundedCornerShape(18.dp),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedBorderColor=Color(0xFFFF79A8),unfocusedBorderColor=Color.DarkGray))
   Spacer(Modifier.height(12.dp))
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("All","Series","Fantasy","Anime").forEach { label -> FilterChip(selected=selected==label,onClick={selected=label},label={Text(label)}) } }
   Spacer(Modifier.height(12.dp))
   Row(verticalAlignment=Alignment.CenterVertically) { Text("Explore packs",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.weight(1f)); Text("${filtered.size} worlds",color=Color.Gray,fontSize=12.sp) }
   Spacer(Modifier.height(10.dp))
   LazyVerticalGrid(columns=GridCells.Fixed(2),contentPadding=PaddingValues(bottom=24.dp),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
    items(filtered) { pack ->
     Column(Modifier.fillMaxWidth().background(Brush.linearGradient(pack.colors),RoundedCornerShape(22.dp)).padding(14.dp)) {
      Box(Modifier.fillMaxWidth().height(104.dp),contentAlignment=Alignment.Center) { Text(pack.emoji,fontSize=66.sp) }
      Text(pack.title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=15.sp)
      Text(pack.subtitle,color=Color.White.copy(alpha=.82f),fontSize=10.sp,maxLines=1)
      Spacer(Modifier.height(10.dp))
      Row(verticalAlignment=Alignment.CenterVertically) { Text("${pack.count} stickers",color=Color.White,fontSize=11.sp); Spacer(Modifier.weight(1f)); Text("Preview  ›",color=Color.White,fontWeight=FontWeight.Bold,fontSize=11.sp) }
     }
    }
   }
  }
 }
}
