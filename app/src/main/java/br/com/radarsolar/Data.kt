package br.com.radarsolar

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.Normalizer
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.concurrent.TimeUnit
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

@Entity(indices=[Index(value=["email"], unique=true)])
data class Account(@PrimaryKey(autoGenerate=true) val id:Long=0, val name:String, val email:String, val salt:String, val hash:String)
@Entity(indices=[Index(value=["accountId","product","issued"], unique=true)])
data class SavedEvent(@PrimaryKey(autoGenerate=true) val id:Long=0, val accountId:Long, val title:String, val note:String, val product:String, val issued:String, val message:String)
@Dao interface SolarDao {
 @Query("SELECT * FROM Account WHERE email=:email LIMIT 1") suspend fun account(email:String):Account?
 @Query("SELECT * FROM Account WHERE id=:id LIMIT 1") suspend fun accountById(id:Long):Account?
 @Insert suspend fun insert(account:Account):Long
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun save(event:SavedEvent):Long
 @Query("SELECT * FROM SavedEvent WHERE accountId=:accountId ORDER BY issued DESC") fun events(accountId:Long):Flow<List<SavedEvent>>
}
@Database(entities=[Account::class,SavedEvent::class],version=1,exportSchema=false)
abstract class SolarDb:RoomDatabase() { abstract fun dao():SolarDao }
object Passwords {
 fun salt():String = Base64.getEncoder().encodeToString(ByteArray(16).also { SecureRandom().nextBytes(it) })
 fun hash(password:String,salt:String):String {
  val spec=PBEKeySpec(password.toCharArray(),Base64.getDecoder().decode(salt),210_000,256)
  return try { Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded) } finally { spec.clearPassword() }
 }
 fun matches(password:String,salt:String,expected:String)=MessageDigest.isEqual(Base64.getDecoder().decode(hash(password,salt)),Base64.getDecoder().decode(expected))
}
fun normalized(value:String)=Normalizer.normalize(value,Normalizer.Form.NFD).replace("\\p{M}".toRegex(),"").lowercase(java.util.Locale.ROOT)
fun displayTime(raw:String):String = runCatching {
 val instant=if(raw.contains("T")) Instant.parse(raw) else LocalDateTime.parse(raw.replace(" ","T")).toInstant(ZoneOffset.UTC)
 DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm 'UTC'",java.util.Locale.forLanguageTag("pt-BR")).withZone(ZoneOffset.UTC).format(instant)
}.getOrDefault(raw+" UTC")
data class Bulletin(val product:String,val issued:String,val message:String) {
 val scale:String? get()=Regex("NOAA\\s+Scale\\s*:\\s*([GSR][1-5])",RegexOption.IGNORE_CASE).find(message)?.groupValues?.get(1)?.uppercase()
 val type:String get()=when { message.contains("CANCEL",true)->"Cancelamento"; message.contains("WARNING:",true)->"Aviso / previsão"; message.contains("WATCH:",true)->"Vigilância / previsão"; message.contains("ALERT:",true)->"Alerta de ocorrência"; else->"Comunicado" }
 val title:String get()=when { product.startsWith("K")->"Atividade geomagnética"; message.contains("Electron",true)->"Fluxo de elétrons"; message.contains("Proton",true)->"Partículas energéticas"; message.contains("X-ray",true)->"Emissão de raios X"; else->"Boletim de clima espacial" }
}
object BulletinParser {
 fun parse(raw:String):List<Bulletin> { val a=JSONArray(raw); return (0 until a.length()).map { a.getJSONObject(it).let { o-> Bulletin(o.getString("product_id"),o.getString("issue_datetime"),o.getString("message")) } }.sortedByDescending { it.issued } }
}
data class RemoteData<T>(val value:T,val consulted:String,val cached:Boolean)
class SolarRepository(private val context:Context) {
 val db=Room.databaseBuilder(context,SolarDb::class.java,"radar-solar.db").build()
 val dao=db.dao()
 private val prefs=context.getSharedPreferences("session",Context.MODE_PRIVATE)
 private val client=OkHttpClient.Builder().connectTimeout(15,TimeUnit.SECONDS).readTimeout(25,TimeUnit.SECONDS).callTimeout(40,TimeUnit.SECONDS).build()
 fun session()=prefs.getLong("account",0)
 suspend fun setSession(id:Long)=withContext(Dispatchers.IO) { check(prefs.edit().putLong("account",id).commit()) }
 private fun fetch(url:String):ByteArray=client.newCall(Request.Builder().url(url).header("Cache-Control","no-cache").build()).execute().use { check(it.isSuccessful) { "Fonte indisponível (${it.code})" }; it.body?.bytes() ?: error("Resposta vazia") }
 suspend fun bulletins():RemoteData<List<Bulletin>> = withContext(Dispatchers.IO) {
  val file=File(context.filesDir,"bulletins.json")
  try { val raw=fetch("https://services.swpc.noaa.gov/products/alerts.json").toString(Charsets.UTF_8); val data=BulletinParser.parse(raw); val time=Instant.now().toString(); file.writeText(JSONObject().put("time",time).put("data",raw).toString()); RemoteData(data,time,false) }
  catch(e:Exception) { if(!file.exists()) throw e; val o=JSONObject(file.readText()); RemoteData(BulletinParser.parse(o.getString("data")),o.getString("time"),true) }
 }
 suspend fun sun(channel:String):RemoteData<ByteArray> = withContext(Dispatchers.IO) {
  val file=File(context.filesDir,"sun-$channel.jpg"); val meta=File(context.filesDir,"sun-$channel.time")
  try { val bytes=fetch("https://sdo.gsfc.nasa.gov/assets/img/latest/latest_1024_0$channel.jpg"); check(android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size)!=null); val time=Instant.now().toString(); file.writeBytes(bytes); meta.writeText(time); RemoteData(bytes,time,false) }
  catch(e:Exception) { if(!file.exists() || !meta.exists()) throw e; RemoteData(file.readBytes(),meta.readText(),true) }
 }
 suspend fun articles():List<Article> = withContext(Dispatchers.IO) { val a=JSONArray(context.assets.open("encyclopedia.json").bufferedReader().use { it.readText() }); (0 until a.length()).map { Article(a.getJSONObject(it)) } }
}
data class Article(val id:String,val title:String,val category:String,val summary:String,val sections:List<Pair<String,String>>,val sources:List<String>,val related:List<String>,val keywords:String) {
 constructor(o:JSONObject):this(o.getString("id"),o.getString("title"),o.getString("category"),o.getString("summary"),(o.getJSONArray("sections")).let { a->(0 until a.length()).map { a.getJSONObject(it).let { s->s.getString("title") to s.getString("text") } } },o.getJSONArray("sources").strings(),o.getJSONArray("related").strings(),o.getString("keywords"))
 fun matches(query:String)=normalized("$title $summary $keywords ${sections.joinToString()}").contains(normalized(query))
}
fun JSONArray.strings()=(0 until length()).map { getString(it) }
