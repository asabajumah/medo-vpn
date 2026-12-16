package com.medovpn.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

private val Navy=Color(0xFF091426); private val Panel=Color(0xFF14243A); private val Blue=Color(0xFF3B82F6); private val Mint=Color(0xFF39D6AE)
data class VpnServer(val id:String,val name:String,val country:String,val city:String,val host:String)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{MedoApp()}}}

@Composable fun MedoApp(){
 val context= LocalContext.current; val prefs= remember { val key=MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(); EncryptedSharedPreferences.create(context,"medo-secure",key,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM) }
 var token by remember { mutableStateOf(prefs.getString("token","")?:"") }; var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }; var servers by remember { mutableStateOf(listOf<VpnServer>()) }; var selected by remember { mutableStateOf<VpnServer?>(null) }; var busy by remember { mutableStateOf(false) }; var action by remember { mutableStateOf("") }; var message by remember { mutableStateOf("Sign in to load your VPN locations") }; var connected by remember { mutableStateOf(false) }; var registerMode by remember { mutableStateOf(false) }
 val client= remember { OkHttpClient.Builder().connectTimeout(15,TimeUnit.SECONDS).readTimeout(30,TimeUnit.SECONDS).build() }
 suspend fun api(path:String,body:JSONObject?=null):JSONObject= withContext(Dispatchers.IO){val url=BuildConfig.API_BASE_URL.trimEnd('/')+"/api"+path;val b=body?.toString()?.toRequestBodyCompat();val req=Request.Builder().url(url).apply{if(token.isNotBlank())header("Authorization","Bearer $token");if(body!=null)post(b!!)}.build();client.newCall(req).execute().use{r->val text=r.body?.string().orEmpty();if(!r.isSuccessful)throw Exception(JSONObject(text.ifBlank{"{}"}).optString("error","Request failed (${r.code})"));JSONObject(text)}}
 LaunchedEffect(token){if(token.isNotBlank())try{val data=api("/servers");val arr=data.getJSONArray("servers");servers=(0 until arr.length()).map{val o=arr.getJSONObject(it);VpnServer(o.getString("id"),o.getString("name"),o.getString("country"),o.getString("city"),o.getString("host"))};message="Choose a location and tap Connect"}catch(e:Exception){message=e.message?:"Unable to load locations"}}
 MaterialTheme(colorScheme=darkColorScheme(primary=Blue,background=Navy,surface=Panel)) { Surface(Modifier.fillMaxSize(),color=Navy){ Column(Modifier.fillMaxSize().padding(22.dp)) {
  Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(42.dp).background(Blue,CircleShape),contentAlignment=Alignment.Center){Text("M",fontWeight=FontWeight.Black,color=Color.White,fontSize=24.sp)};Spacer(Modifier.width(10.dp));Column{Text("MEDO VPN",fontWeight=FontWeight.ExtraBold,fontSize=22.sp,color=Color.White);Text("PRIVATE CONNECTION",fontSize=10.sp,color=Mint,letterSpacing=2.sp)};Spacer(Modifier.weight(1f));Text("● SECURE",color=Mint,fontSize=11.sp)}
  Spacer(Modifier.height(32.dp))
  if(token.isBlank()) { Text("Welcome back",fontSize=27.sp,fontWeight=FontWeight.Bold,color=Color.White);Text("Sign in to your Medo VPN account",color=Color.LightGray);Spacer(Modifier.height(20.dp));OutlinedTextField(email,{email=it},label={Text("Email")},singleLine=true,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(10.dp));OutlinedTextField(password,{password=it},label={Text("Password")},singleLine=true,modifier=Modifier.fillMaxWidth());Spacer(Modifier.height(14.dp));Button(onClick={action=if(registerMode)"register" else "login";busy=true;message=if(registerMode)"Creating account…" else "Signing in…"},enabled=!busy,modifier=Modifier.fillMaxWidth()){Text(if(registerMode)"CREATE ACCOUNT" else "SIGN IN")};TextButton(onClick={registerMode=!registerMode}){Text(if(registerMode)"Already have an account? Sign in" else "Create an account")};Text("Set API_BASE_URL to your HTTPS API host before release.",color=Color.Gray,fontSize=11.sp)
  } else {
   Box(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(24.dp)).padding(24.dp),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(150.dp).background(if(connected)Mint.copy(alpha=.12f) else Blue.copy(alpha=.12f),CircleShape),contentAlignment=Alignment.Center){Box(Modifier.size(112.dp).background(if(connected)Mint else Blue,CircleShape),contentAlignment=Alignment.Center){Text(if(connected)"✓" else "M",fontSize=48.sp,color=Color.White,fontWeight=FontWeight.Bold)}};Spacer(Modifier.height(18.dp));Text(if(connected)"CONNECTION ACTIVE" else "YOUR PRIVACY, PROTECTED",color=if(connected)Mint else Color.White,fontWeight=FontWeight.Bold);Text(message,color=Color.LightGray,fontSize=12.sp)} }
   Spacer(Modifier.height(20.dp));Row(verticalAlignment=Alignment.CenterVertically){Text("VPN LOCATIONS",fontWeight=FontWeight.Bold,color=Color.White);Spacer(Modifier.weight(1f));Text("${servers.size} available",color=Color.Gray,fontSize=12.sp)};Spacer(Modifier.height(8.dp))
   LazyColumn(Modifier.weight(1f)){items(servers){s->Row(Modifier.fillMaxWidth().padding(vertical=4.dp).background(if(selected?.id==s.id)Blue.copy(alpha=.18f) else Panel,RoundedCornerShape(12.dp)).clickable{selected=s}.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text("🌐",fontSize=22.sp);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(s.name,color=Color.White,fontWeight=FontWeight.SemiBold);Text("${s.city}, ${s.country}",color=Color.Gray,fontSize=12.sp)};if(selected?.id==s.id)Text("SELECTED",color=Mint,fontSize=10.sp)}}}
   Button(onClick={action="profile";busy=true;message="Preparing secure profile…"},enabled=!busy&&selected!=null,modifier=Modifier.fillMaxWidth().height(54.dp)){Text("IMPORT VPN PROFILE",fontWeight=FontWeight.Bold)};Spacer(Modifier.height(8.dp));Text("Imports the profile into an installed OpenVPN-compatible app. This APK does not yet embed the tunnel engine.",color=Color.Gray,fontSize=10.sp);TextButton(onClick={token="";prefs.edit().remove("token").apply();servers=emptyList()}){Text("Sign out")}
  }
  Spacer(Modifier.height(8.dp));Text("Medo VPN · Secure by design",color=Color.Gray,fontSize=11.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
 } } }
 // Actions are executed from a lifecycle-aware effect after button intent state changes.
 LaunchedEffect(action){if(action.isBlank())return@LaunchedEffect;try{if(action=="login"||action=="register"){val body=JSONObject().put("email",email).put("password",password);val d=api(if(action=="register")"/auth/register" else "/auth/login",body);token=d.getString("token");prefs.edit().putString("token",token).apply();message="Signed in"}else if(action=="profile"){val s=selected?:throw Exception("Select a VPN location first");val data=withContext(Dispatchers.IO){val url=BuildConfig.API_BASE_URL.trimEnd('/')+"/api/profile/${s.id}";val req=Request.Builder().url(url).header("Authorization","Bearer $token").build();client.newCall(req).execute().use{r->if(!r.isSuccessful)throw Exception(r.body?.string()?:"Profile download failed");r.body!!.bytes()}};val file=File(context.cacheDir,"medo-${s.id}.ovpn");file.writeBytes(data);val creds=api("/vpn-credentials");message="VPN username: ${creds.optString("username")} · VPN password: ${creds.optString("password")} (enter these in your VPN client)";val uri=FileProvider.getUriForFile(context,"${context.packageName}.files",file);val intent=Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/x-openvpn-profile").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);context.startActivity(Intent.createChooser(intent,"Import Medo VPN profile"));message="Profile handed to VPN client. Use the VPN credentials displayed above to sign in."}}catch(e:Exception){message=e.message?:"Operation failed"}finally{busy=false;action=""}}
}
private fun String.toRequestBodyCompat()=okhttp3.RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"),this)
