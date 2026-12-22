package com.vexora.app
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
private val black=Color(0xFF000000);private val surface=Color(0xFF141416);private val purple=Color(0xFFC5A6F5)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{MaterialTheme(colorScheme=darkColorScheme(background=black,surface=surface,primary=purple)){VexoraScreen()}}}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun VexoraScreen(vm:ChatViewModel=viewModel()){
 val s by vm.ui.collectAsState();var drawer by remember{mutableStateOf(false)};var menu by remember{mutableStateOf(false)};var plus by remember{mutableStateOf(false)};var input by remember{mutableStateOf("")};var dialog by remember{mutableStateOf("")};var title by remember{mutableStateOf("")};var memoryKey by remember{mutableStateOf("")};var memoryValue by remember{mutableStateOf("")}
 val speech=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){it.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let{spoken->input=spoken}}
 ModalNavigationDrawer(drawerState=rememberDrawerState(if(drawer)DrawerValue.Open else DrawerValue.Closed),drawerContent={ModalDrawerSheet(drawerContainerColor=surface){
 Text("Vexora",Modifier.padding(24.dp),style=MaterialTheme.typography.headlineMedium,color=purple,fontWeight=FontWeight.Bold)
 NavigationDrawerItem(label={Text("New chat")},selected=false,onClick={vm.newChat();drawer=false},icon={Icon(Icons.Default.Add,null)})
 Text("CHAT HISTORY",Modifier.padding(18.dp),color=Color.Gray)
 s.chats.forEach{c->NavigationDrawerItem(label={Text(c.title,maxLines=1)},selected=c.id==s.id,onClick={vm.open(c.id);drawer=false},icon={Icon(Icons.Default.ChatBubbleOutline,null)})}
 }}){
 Scaffold(containerColor=black,topBar={Row(Modifier.fillMaxWidth().padding(10.dp),horizontalArrangement=Arrangement.SpaceBetween){
 IconButton(onClick={drawer=true},Modifier.background(surface,CircleShape)){Icon(Icons.Default.Menu,null)}
 Row(Modifier.background(surface,CircleShape)){IconButton(onClick=vm::newChat){Icon(Icons.Default.Edit,null,tint=purple)};IconButton(onClick={menu=true}){Icon(Icons.Default.MoreHoriz,null)}}
 }},bottomBar={Column(Modifier.fillMaxWidth().background(black).padding(12.dp)){
 Row(Modifier.fillMaxWidth().background(surface,RoundedCornerShape(28.dp)).padding(6.dp),verticalAlignment=Alignment.CenterVertically){
 IconButton(onClick={plus=true}){Icon(Icons.Default.Add,null,tint=purple)}
 TextField(input,{input=it},Modifier.weight(1f),placeholder={Text("Message Vexora…")},maxLines=6,colors=TextFieldDefaults.colors(focusedContainerColor=Color.Transparent,unfocusedContainerColor=Color.Transparent,focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent))
 if(input.isBlank())IconButton(onClick={speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM))}){Icon(Icons.Default.Mic,null,tint=purple)}else IconButton(onClick={vm.send(input);input=""}){Icon(Icons.Default.ArrowUpward,null,tint=purple)}
 };Text("Vexora can make mistakes. Check important information.",Modifier.align(Alignment.CenterHorizontally),color=Color.Gray,style=MaterialTheme.typography.labelSmall)
 }}){padding->
 Column(Modifier.fillMaxSize().padding(padding)){
 if(s.online==false)Text("Offline · Backend unavailable",Modifier.fillMaxWidth().background(Color(0xFF3A2020)).padding(8.dp),color=Color(0xFFFFB4AB))
 LazyColumn(Modifier.weight(1f).padding(horizontal=16.dp),contentPadding=PaddingValues(vertical=18.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){
 items(s.messages,key={it.id}){m->if(m.user)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){Text(m.text,Modifier.background(Color(0xFF1E1F24),RoundedCornerShape(20.dp)).clickable{title=m.text;dialog="message"}.padding(13.dp),color=Color.White)}else Row(horizontalArrangement=Arrangement.Start){Column{Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.AutoAwesome,null,tint=purple);Text(" Vexora",fontWeight=FontWeight.Bold)};Text(m.text,color=Color(0xFFE5E5E8))}}}
 if(s.busy)item{CircularProgressIndicator(Modifier.size(20.dp),strokeWidth=2.dp)}
 s.error?.let{e->item{Column{Text(e,color=Color(0xFFFFB4AB));TextButton(onClick=vm::retry){Text("Retry")}}}}
 }
 }
 }}
 if(menu)ModalBottomSheet(onDismissRequest={menu=false},containerColor=surface){Column(Modifier.padding(20.dp)){
 listOf("Rename chat","Memory manager","Backend status","Clear current chat","Settings · Voice / timeout / retry").forEach{TextButton(onClick={dialog=it;menu=false}){Text(it)}}
 }}
 if(plus)ModalBottomSheet(onDismissRequest={plus=false},containerColor=surface){Column(Modifier.padding(20.dp)){
 listOf("Camera","Gallery","Files / Docs","Quick Save to Memory").forEach{TextButton(onClick={plus=false;dialog=it}){Text(it)}}
 }}
 if(dialog.isNotBlank())AlertDialog(onDismissRequest={dialog=""},title={Text(dialog)},text={
 when(dialog){
 "Rename chat"->OutlinedTextField(title,{title=it},label={Text("Chat name")})
 "Memory manager","Quick Save to Memory"->Column{OutlinedTextField(memoryKey,{memoryKey=it},label={Text("Key")});OutlinedTextField(memoryValue,{memoryValue=it},label={Text("Value")})}
 "Backend status"->Text(if(s.online==true)"Online · ${s.latency} ms" else "Offline / unavailable")
 "Clear current chat"->Text("Clear all messages in this conversation?")
 "Settings · Voice / timeout / retry"->Text("Speech recognition is available. Network read timeout: 120 seconds. Retry is available after errors.")
 else->Text("Use Android system picker for this attachment in the next setup step.")
 }
 },confirmButton={TextButton(onClick={when(dialog){"Rename chat"->vm.rename(title);"Memory manager","Quick Save to Memory"->vm.memory(memoryKey,memoryValue);"Clear current chat"->vm.clear()};dialog=""}){Text("Save")}},dismissButton={TextButton(onClick={dialog=""}){Text("Close")}})
}
