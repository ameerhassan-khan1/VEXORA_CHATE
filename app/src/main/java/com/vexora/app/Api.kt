package com.vexora.app
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit
data class ChatRequest(val session_id:String,val message:String,val image_base64:String?=null)
data class ChatResponse(val assistant:String="Vexora",val session_id:String,val reply:String,val image_url:String?=null)
data class MemoryRequest(val key:String,val value:String)
interface VexoraApi {
 @GET("health") suspend fun health():retrofit2.Response<okhttp3.ResponseBody>
 @POST("chat") suspend fun chat(@Body body:ChatRequest):ChatResponse
 @POST("memory") suspend fun memory(@Body body:MemoryRequest):retrofit2.Response<okhttp3.ResponseBody>
}
object ApiClient {
 val api:VexoraApi=Retrofit.Builder().baseUrl(BuildConfig.BASE_URL).client(OkHttpClient.Builder().connectTimeout(20,TimeUnit.SECONDS).readTimeout(120,TimeUnit.SECONDS).retryOnConnectionFailure(true).build()).addConverterFactory(GsonConverterFactory.create()).build().create(VexoraApi::class.java)
}