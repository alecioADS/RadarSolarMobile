package br.com.radarsolar

import android.os.Bundle
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*

class MainActivity:ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent {
  MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF19DCF5),onPrimary=Color(0xFF06101E),background=Color(0xFF06101E),surface=Color(0xFF13243A),onSurface=Color(0xFFF5F7FA),secondary=Color(0xFFFFA12B)),typography=Typography()) { Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) { RadarApp() } }
 } }
}
@Composable fun RadarApp(vm:SolarViewModel=viewModel()) {
 val s by vm.state.collectAsStateWithLifecycle()
 if(!s.ready) { Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) { CircularProgressIndicator() };return }
 if(s.account==null) { key("auth") { AuthScreen(s,vm) };return }
 key(s.account!!.id) { ProtectedApp(s,vm) }
}
@Composable fun AuthScreen(s:UiState,vm:SolarViewModel) {
 var register by rememberSaveable { mutableStateOf(false) };var name by rememberSaveable { mutableStateOf("") };var email by rememberSaveable { mutableStateOf("") }
 var password by remember { mutableStateOf("") };var confirm by remember { mutableStateOf("") }
 LaunchedEffect(s.notice) { if(s.notice?.startsWith("Cadastro concluído")==true) { register=false;password="";confirm="" } }
 BackHandler(register) { register=false;vm.clearMessage() }
 Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(14.dp)) {
  Image(painterResource(R.drawable.brand),"Radar Solar",Modifier.fillMaxWidth().height(220.dp),contentScale=ContentScale.Fit)
  Text(if(register) "Crie sua conta" else "Explore o Sol. Entenda seus sinais.",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
  Text("Imagens reais • Ciência • Seu diário solar",style=MaterialTheme.typography.bodyMedium)
  if(register) Field(name,{name=it},"Nome")
  Field(email,{email=it},"E-mail",keyboard=KeyboardType.Email)
  Field(password,{password=it},"Senha",secret=true)
  if(register) { Text("Ao menos 8 caracteres",style=MaterialTheme.typography.bodySmall);Field(confirm,{confirm=it},"Confirmar senha",secret=true) }
  Message(s.error,true);Message(s.notice)
  Button(onClick={vm.authenticate(register,name,email,password,confirm)},enabled=!s.busy,modifier=Modifier.fillMaxWidth()) { Text(if(s.busy) "Aguarde…" else if(register) "Cadastrar" else "Entrar") }
  TextButton(onClick={register=!register;password="";confirm="";vm.clearMessage()}) { Text(if(register) "Já tenho conta • Entrar" else "Criar uma conta") }
  Text("Conta local neste aparelho. Seus eventos ficam disponíveis offline.",style=MaterialTheme.typography.bodySmall)
 }
}
@Composable fun Field(value:String,onChange:(String)->Unit,label:String,secret:Boolean=false,keyboard:KeyboardType=KeyboardType.Text,multiline:Boolean=false) {
 OutlinedTextField(value,onChange,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=!multiline,minLines=if(multiline) 4 else 1,visualTransformation=if(secret) PasswordVisualTransformation() else VisualTransformation.None,keyboardOptions=KeyboardOptions(keyboardType=if(secret) KeyboardType.Password else keyboard))
}
@Composable fun Message(text:String?,error:Boolean=false) { if(text!=null) Text(text,color=if(error) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.bodyMedium) }
@Composable fun Page(title:String,content:@Composable ColumnScope.()->Unit) {
 Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) { Text(title,style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold);content();Spacer(Modifier.height(12.dp)) }
}
@Composable fun KnowledgePage(title:String,backLabel:String,onBack:()->Unit,contentKey:String,content:@Composable ColumnScope.()->Unit) {
 Column(Modifier.fillMaxSize()) {
  Surface(color=MaterialTheme.colorScheme.background) {
   OutlinedButton(onClick=onBack,modifier=Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=8.dp)) {
    Icon(Icons.Outlined.ArrowBack,contentDescription=null)
    Spacer(Modifier.width(8.dp))
    Text(backLabel)
   }
  }
  HorizontalDivider()
  Box(Modifier.weight(1f)) {
   key(contentKey) { Page(title,content) }
  }
 }
}
@Composable fun Panel(content:@Composable ColumnScope.()->Unit) { Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content) } }
@Composable fun ProtectedApp(s:UiState,vm:SolarViewModel) {
 val nav=rememberNavController(); val entry by nav.currentBackStackEntryAsState();val route=entry?.destination?.route ?: "home"
 var selectedProduct by rememberSaveable { mutableStateOf<String?>(null) }
 var selectedIssued by rememberSaveable { mutableStateOf("") }
 var selectedMessage by rememberSaveable { mutableStateOf("") }
 val selected=selectedProduct?.let { Bulletin(it,selectedIssued,selectedMessage) }
 val tabs=listOf("home" to "Início","sun" to "Sol","alerts" to "Alertas","saved" to "Salvos")
 fun go(dest:String) { vm.clearMessage(); nav.navigate(dest) { popUpTo("home") { saveState=true }; launchSingleTop=true;restoreState=true } }
 Scaffold(containerColor=MaterialTheme.colorScheme.background,bottomBar={NavigationBar { tabs.forEachIndexed { i,t->NavigationBarItem(selected=route==t.first,onClick={go(t.first)},icon={Icon(when(i){0->Icons.Outlined.Home;1->Icons.Outlined.WbSunny;2->Icons.Outlined.Notifications;else->Icons.Outlined.BookmarkBorder},contentDescription=null)},label={Text(t.second)}) } } }) { padding->
  Box(Modifier.padding(padding)) { NavHost(nav,startDestination="home") {
   composable("home") { Home(s,vm,{go(it)}) }
   composable("sun") { Sun(s,vm) }
   composable("alerts") { Alerts(s,vm) { selectedProduct=it.product;selectedIssued=it.issued;selectedMessage=it.message;vm.clearMessage();nav.navigate("record") } }
   composable("saved") { Saved(s) { go("alerts") } }
   composable("record") { val b=selected; if(b==null) { LaunchedEffect(Unit) { nav.popBackStack() } } else Record(s,b,vm,{nav.popBackStack()}) { nav.navigate("saved") { popUpTo("record") { inclusive=true };launchSingleTop=true } } }
  } }
 }
}
@Composable fun Home(s:UiState,vm:SolarViewModel,go:(String)->Unit) {
 var knowledge by rememberSaveable { mutableStateOf(false) };var articleId by rememberSaveable { mutableStateOf<String?>(null) };var query by rememberSaveable { mutableStateOf("") };var category by rememberSaveable { mutableStateOf("Todas") }
 BackHandler(knowledge) { if(articleId!=null) articleId=null else knowledge=false }
 if(knowledge) {
  val article=s.articles.find { it.id==articleId }
  KnowledgePage(
   title=article?.title ?: "Enciclopédia solar",
   backLabel=if(article!=null) "Voltar ao índice" else "Voltar ao início",
   onBack={if(articleId!=null) articleId=null else knowledge=false},
   contentKey=article?.id ?: "index"
  ) {
   if(article==null) {
    Text("Conhecimento disponível offline • Fontes oficiais")
    Field(query,{query=it},"Buscar termos, siglas e títulos")
    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) { (listOf("Todas")+s.articles.map { it.category }.distinct()).forEach { c-> FilterChip(selected=category==c,onClick={category=c},label={Text(c)}) } }
    val filtered=s.articles.filter { (category=="Todas" || it.category==category) && it.matches(query) }
    if(filtered.isEmpty()) Text("Nenhum artigo encontrado. Tente outro termo.")
    filtered.forEach { a-> Panel { Text(a.category,color=MaterialTheme.colorScheme.primary);Text(a.title,style=MaterialTheme.typography.titleLarge);Text(a.summary);TextButton(onClick={articleId=a.id}) { Text("Ler artigo →") } } }
   } else key(article.id) {
    Text(article.summary,style=MaterialTheme.typography.titleMedium)
    article.sections.forEach { (title,text)-> Text(title,style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary);Text(text,style=MaterialTheme.typography.bodyLarge) }
    Text("Artigos relacionados",style=MaterialTheme.typography.titleMedium)
    article.related.forEach { id->s.articles.find { it.id==id }?.let { a-> TextButton(onClick={articleId=id}) { Text(a.title) } } }
    Text("Fontes oficiais",style=MaterialTheme.typography.titleMedium)
    val uri=LocalUriHandler.current
    article.sources.forEach { url-> TextButton(onClick={uri.openUri(url)}) { Text(url) } }
   }
  };return
 }
 Page("Radar Solar") {
  Image(painterResource(R.drawable.symbol),null,Modifier.align(Alignment.CenterHorizontally).size(140.dp))
  Text("Olá, ${s.account?.name}",style=MaterialTheme.typography.titleLarge)
  Text("Um olhar para nossa estrela",color=MaterialTheme.colorScheme.primary)
  Panel {
   Text("Último boletim carregado",style=MaterialTheme.typography.titleMedium)
   if(s.feedLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
   Message(s.feedError,true)
   s.feed?.let { f-> Text((if(f.cached) "Cache • " else "Consultado • ")+displayTime(f.consulted));f.value.firstOrNull()?.let { b->Text("${b.title} • ${b.scale ?: b.product}");Text("${b.type} • ${displayTime(b.issued)}");Text("Registro emitido nesta data; não representa necessariamente a condição atual.") } ?: Text("Nenhum boletim retornado.") } ?: Text("Nenhum boletim disponível.")
   TextButton(onClick={vm.refreshFeed()},enabled=!s.feedLoading) { Text("Atualizar boletins") }
  }
  Button(onClick={go("sun")},modifier=Modifier.fillMaxWidth()) { Text("Sol agora") }
  OutlinedButton(onClick={go("alerts")},modifier=Modifier.fillMaxWidth()) { Text("Consultar alertas") }
  OutlinedButton(onClick={go("saved")},modifier=Modifier.fillMaxWidth()) { Text("Meus eventos salvos") }
  Panel { Text("Conhecimento",style=MaterialTheme.typography.titleLarge);Text("Do plasma às auroras: descubra a ciência por trás dos boletins.");Button(onClick={knowledge=true}) { Text("Explorar enciclopédia") } }
  TextButton(onClick={vm.logout()}) { Text("Sair da conta") }
 }
}
@Composable fun Sun(s:UiState,vm:SolarViewModel) {
 LaunchedEffect(Unit) { if(s.sun==null && !s.sunLoading) vm.loadSun() }
 Page("Sol agora") {
  Text("Observatório de Dinâmica Solar • AIA",color=MaterialTheme.colorScheme.primary)
  Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) { listOf("171","304").forEach { c->FilterChip(selected=s.channel==c,onClick={vm.loadSun(c)},label={Text("$c Å")}) } }
  if(s.sunLoading) { LinearProgressIndicator(Modifier.fillMaxWidth());Text("Consultando imagem oficial…") }
  Message(s.sunError,true)
  val bitmap=remember(s.sun) { s.sun?.value?.let { BitmapFactory.decodeByteArray(it,0,it.size)?.asImageBitmap() } }
  bitmap?.let { Image(it,"Imagem real do Sol no canal ${s.channel} angstroms",Modifier.fillMaxWidth().aspectRatio(1f),contentScale=ContentScale.Fit) }
  s.sun?.let { Text(if(it.cached) "Imagem em cache" else "Imagem da fonte oficial");Text("Consultada em ${displayTime(it.consulted)}") }
  Text("NASA/SDO e equipe AIA",style=MaterialTheme.typography.bodySmall)
  Text(if(s.channel=="171") "171 Å destaca estruturas da coroa, como arcos de plasma." else "304 Å destaca material da cromosfera e região de transição, incluindo proeminências.")
  Button(onClick={vm.loadSun()},enabled=!s.sunLoading) { Text(if(s.sunError!=null) "Tentar novamente" else "Atualizar imagem") }
  val uri=LocalUriHandler.current;TextButton(onClick={uri.openUri("https://sdo.gsfc.nasa.gov/data/")}) { Text("Fonte: NASA SDO") }
 }
}
@Composable fun Alerts(s:UiState,vm:SolarViewModel,save:(Bulletin)->Unit) {
 Page("Alertas") {
  Text("Boletins oficiais • NOAA SWPC",color=MaterialTheme.colorScheme.primary)
  Text("Mais recentes primeiro. Emissões anteriores e previsões não confirmam a condição atual. Horários em UTC.")
  if(s.feedLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
  Message(s.feedError,true)
  Button(onClick={vm.refreshFeed()},enabled=!s.feedLoading) { Text(if(s.feedError!=null) "Tentar novamente" else "Atualizar boletins") }
  s.feed?.let { f->Text((if(f.cached) "Dados em cache • Última consulta: " else "Consultado em ")+displayTime(f.consulted));if(f.value.isEmpty()) Text("Nenhum boletim disponível nesta consulta.")
   f.value.forEach { b->key(b.product,b.issued) { var expanded by rememberSaveable { mutableStateOf(false) };Panel {
    Text(b.title,style=MaterialTheme.typography.titleLarge);Text("${b.type} • ${b.scale ?: "Sem escala identificada"}",color=MaterialTheme.colorScheme.secondary)
    Text("${b.product} • ${displayTime(b.issued)}");Text("Boletim emitido nesta data; consulte a validade no original.",style=MaterialTheme.typography.bodySmall)
    TextButton(onClick={expanded=!expanded}) { Text(if(expanded) "Recolher boletim" else "Ler boletim original (inglês)") };if(expanded) SelectionContainerText(b.message)
    Button(onClick={save(b)}) { Text("Salvar evento") }
   } } }
  }
 }
}
@Composable fun SelectionContainerText(text:String) { androidx.compose.foundation.text.selection.SelectionContainer { Text(text,style=MaterialTheme.typography.bodyMedium) } }
@Composable fun Record(s:UiState,b:Bulletin,vm:SolarViewModel,back:()->Unit,done:()->Unit) {
 var title by rememberSaveable(b.product,b.issued) { mutableStateOf(b.title) };var note by rememberSaveable(b.product,b.issued) { mutableStateOf("") }
 Page("Registrar evento") {
  TextButton(onClick=back,enabled=!s.busy) { Text("← Voltar aos alertas") }
  Field(title,{title=it},"Título do evento");Field(note,{note=it},"Sua anotação",multiline=true)
  Panel { Text("Confira o boletim",style=MaterialTheme.typography.titleMedium);Text("${b.product} • ${displayTime(b.issued)}");Text(b.type);SelectionContainerText(b.message) }
  Message(s.error,true)
  Button(onClick={vm.save(b,title,note,done)},enabled=!s.busy,modifier=Modifier.fillMaxWidth()) { Text(if(s.busy) "Salvando…" else "Salvar no meu diário") }
 }
}
@Composable fun Saved(s:UiState,alerts:()->Unit) {
 Page("Salvos") {
  Text("Seu diário solar • Disponível offline",color=MaterialTheme.colorScheme.primary);Message(s.notice)
  if(s.events.isEmpty()) Panel { Text("Seu diário começa aqui",style=MaterialTheme.typography.titleLarge);Text("Você ainda não salvou eventos nesta conta. Escolha um boletim e registre o que chamou sua atenção.");Button(onClick=alerts) { Text("Explorar alertas") } }
  s.events.forEach { e-> key(e.id) { var expanded by rememberSaveable { mutableStateOf(false) };Panel { Text(e.title,style=MaterialTheme.typography.titleLarge);Text("Boletim: ${displayTime(e.issued)}");Text(e.note.ifBlank { "Sem anotação." });TextButton(onClick={expanded=!expanded}) { Text(if(expanded) "Recolher" else "Ver boletim salvo") };if(expanded) { Text(e.product);SelectionContainerText(e.message) } } } }
 }
}
