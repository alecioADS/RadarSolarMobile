package br.com.radarsolar
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class UiState(val ready:Boolean=false,val account:Account?=null,val busy:Boolean=false,val error:String?=null,val notice:String?=null,val feed:RemoteData<List<Bulletin>>?=null,val feedLoading:Boolean=false,val feedError:String?=null,val sun:RemoteData<ByteArray>?=null,val sunLoading:Boolean=false,val sunError:String?=null,val channel:String="171",val events:List<SavedEvent> = emptyList(),val articles:List<Article> = emptyList())
class SolarViewModel(app:Application):AndroidViewModel(app) {
 private val repo=SolarRepository(app)
 private val mutable=MutableStateFlow(UiState())
 val state=mutable.asStateFlow()
 private var eventsJob:Job?=null
 private var sunJob:Job?=null
 init { viewModelScope.launch { val account=repo.dao.accountById(repo.session()); val articles=repo.articles(); mutable.update { it.copy(ready=true,account=account,articles=articles) }; observeEvents(account); if(account!=null) refreshFeed() } }
 private fun observeEvents(account:Account?) { eventsJob?.cancel(); mutable.update { it.copy(events=emptyList()) }; if(account!=null) eventsJob=viewModelScope.launch { repo.dao.events(account.id).collect { rows->mutable.update { it.copy(events=rows) } } } }
 fun clearMessage() { mutable.update { it.copy(error=null,notice=null) } }
 fun authenticate(register:Boolean,name:String,email:String,password:String,confirmation:String) {
  if(state.value.busy) return
  mutable.update { it.copy(busy=true,error=null,notice=null) }
  viewModelScope.launch {
   try {
    val mail=email.trim().lowercase(java.util.Locale.ROOT)
    require(android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches()) { "Informe um e-mail válido." }
    if(register) {
     require(name.trim().length>=2) { "Informe seu nome (ao menos 2 caracteres)." }
     require(password.length>=8) { "Use uma senha com ao menos 8 caracteres." }
     require(password==confirmation) { "As senhas não conferem." }
     require(repo.dao.account(mail)==null) { "Este e-mail já está cadastrado." }
     withContext(Dispatchers.Default) { val salt=Passwords.salt(); repo.dao.insert(Account(name=name.trim(),email=mail,salt=salt,hash=Passwords.hash(password,salt))) }
     mutable.update { it.copy(notice="Cadastro concluído. Entre com sua conta.") }
    } else {
     val account=repo.dao.account(mail)
     require(account!=null && withContext(Dispatchers.Default) { Passwords.matches(password,account.salt,account.hash) }) { "E-mail ou senha incorretos." }
     repo.setSession(account.id); mutable.update { it.copy(account=account) }; observeEvents(account); refreshFeed()
    }
   } catch(e:Exception) { mutable.update { it.copy(error=if(e is android.database.sqlite.SQLiteConstraintException) "Este e-mail já está cadastrado." else e.message ?: "Não foi possível concluir.") } }
   finally { mutable.update { it.copy(busy=false) } }
  }
 }
 fun logout() { viewModelScope.launch { repo.setSession(0); observeEvents(null); mutable.update { it.copy(account=null,error=null,notice=null) } } }
 fun refreshFeed() { if(state.value.feedLoading)return; mutable.update { it.copy(feedLoading=true,feedError=null) }; viewModelScope.launch { try { val data=repo.bulletins(); mutable.update { it.copy(feed=data,feedError=if(data.cached) "Sem atualização da fonte. Exibindo cache." else null) } } catch(e:Exception) { mutable.update { it.copy(feedError="Boletins indisponíveis. Verifique a conexão e tente novamente.") } } finally { mutable.update { it.copy(feedLoading=false) } } } }
 fun loadSun(channel:String=state.value.channel) {
  sunJob?.cancel(); mutable.update { it.copy(channel=channel,sun=null,sunLoading=true,sunError=null) }
  sunJob=viewModelScope.launch { try { val data=repo.sun(channel); ensureActive(); mutable.update { it.copy(sun=data,sunError=if(data.cached) "Sem atualização da fonte. Exibindo cache." else null) } } catch(e:CancellationException) { throw e } catch(e:Exception) { mutable.update { it.copy(sunError="Imagem indisponível. Verifique a conexão e tente novamente.") } } finally { if(isActive) mutable.update { it.copy(sunLoading=false) } } }
 }
 fun save(b:Bulletin,title:String,note:String,onSaved:()->Unit) {
  if(state.value.busy)return
  if(title.trim().isBlank()) { mutable.update { it.copy(error="Informe um título para o evento.") };return }
  val account=state.value.account ?:return
  mutable.update { it.copy(busy=true,error=null) }
  viewModelScope.launch { try { val id=repo.dao.save(SavedEvent(accountId=account.id,title=title.trim(),note=note.trim(),product=b.product,issued=b.issued,message=b.message)); mutable.update { it.copy(notice=if(id == -1L) "Este boletim já está salvo nesta conta." else "Evento salvo com sucesso.") }; onSaved() } catch(e:Exception) { mutable.update { it.copy(error="Não foi possível salvar. Tente novamente.") } } finally { mutable.update { it.copy(busy=false) } } }
 }
}
