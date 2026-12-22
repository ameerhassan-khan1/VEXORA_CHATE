package com.vexora.app
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
private val Application.store by preferencesDataStore("vexora")
data class Msg(val id:String=UUID.randomUUID().toString(),val text:String,val user:Boolean)
data class Chat(val id:String,val title:String,val messages:List<Msg> = emptyList())
data class UiState(val chats:List<Chat> = emptyList(),val id:String="",val messages:List<Msg> = emptyList(),val busy:Boolean=false,val error:String?=null,val online:Boolean?=null,val latency:Long?=null)
class ChatViewModel(app:Application):AndroidViewModel(app) {
 private val prefs=app.store;private val api=ApiClient.api;private val gson=Gson()
 private val chatsKey=stringPreferencesKey("chats");private val idKey=stringPreferencesKey("session")
 private val _ui=MutableStateFlow(UiState());val ui:StateFlow<UiState> = _ui.asStateFlow()
 init { viewModelScope.launch { val p=prefs.data.first();val all=runCatching{gson.fromJson<List<Chat>>(p[chatsKey],object:TypeToken<List<Chat>>(){}.type)}.getOrNull().orEmpty();val id=p[idKey]?:UUID.randomUUID().toString();val list=if(all.isEmpty())listOf(Chat(id,"New chat"))else all;_ui.value=UiState(list,id,list.firstOrNull{it.id==id}?.messages.orEmpty());save(list,id);health() } }
 private suspend fun save(list:List<Chat>,id:String=_ui.value.id){prefs.edit{it[chatsKey]=gson.toJson(list);it[idKey]=id};_ui.value=_ui.value.copy(chats=list,id=id,messages=list.firstOrNull{it.id==id}?.messages.orEmpty())}
 fun newChat(){viewModelScope.launch{val id=UUID.randomUUID().toString();save(listOf(Chat(id,"New chat"))+_ui.value.chats,id);_ui.value=_ui.value.copy(error=null)}}
 fun open(id:String){viewModelScope.launch{save(_ui.value.chats,id);_ui.value=_ui.value.copy(error=null)}}
 fun rename(title:String){viewModelScope.launch{save(_ui.value.chats.map{if(it.id==_ui.value.id)it.copy(title=title)else it})}}
 fun clear(){viewModelScope.launch{save(_ui.value.chats.map{if(it.id==_ui.value.id)it.copy(messages=emptyList())else it});_ui.value=_ui.value.copy(error=null)}}
 fun send(text:String){if(text.isBlank()||_ui.value.busy)return;viewModelScope.launch{val user=Msg(text=text,user=true);val before=_ui.value.messages+user;_ui.value=_ui.value.copy(messages=before,busy=true,error=null);persist(before);try{val r=api.chat(ChatRequest(_ui.value.id,text));persist(before+Msg(text=r.reply,user=false));_ui.value=_ui.value.copy(busy=false)}catch(e:retrofit2.HttpException){_ui.value=_ui.value.copy(busy=false,error=if(e.code()==429)"Rate limit reached. Wait and retry." else "Server error: ${e.code()}")}catch(_:Exception){_ui.value=_ui.value.copy(busy=false,error="Offline: backend unreachable. Retry when connected.")}}}
 private suspend fun persist(messages:List<Msg>){val list=_ui.value.chats.map{if(it.id==_ui.value.id)it.copy(messages=messages,title=it.title.takeUnless{x->x=="New chat"}?:messages.firstOrNull{m->m.user}?.text?.take(32)?:"New chat")else it};save(list)}
 fun retry(){_ui.value.messages.lastOrNull{it.user}?.let{send(it.text)}}
 fun health(){viewModelScope.launch{val t=System.currentTimeMillis();try{val r=api.health();_ui.value=_ui.value.copy(online=r.isSuccessful,latency=System.currentTimeMillis()-t)}catch(_:Exception){_ui.value=_ui.value.copy(online=false)}}}
 fun memory(key:String,value:String){viewModelScope.launch{runCatching{api.memory(MemoryRequest(key,value))}.onFailure{_ui.value=_ui.value.copy(error="Memory save failed")}}}
}