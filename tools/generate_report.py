#!/usr/bin/env python3
"""Relatório A4 do projeto real. Requer reportlab e Pillow; não cria telas fictícias."""
from pathlib import Path
import json, sys
from xml.sax.saxutils import escape
from reportlab.pdfgen import canvas
from reportlab.lib import colors
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.platypus import BaseDocTemplate, PageTemplate, Frame, Paragraph, Spacer, PageBreak, Table, TableStyle, Image, KeepTogether
from reportlab.platypus.tableofcontents import TableOfContents
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.graphics.shapes import Drawing, Rect, String, Line, Polygon
from PIL import Image as PILImage
sys.path.insert(0,str(Path(__file__).resolve().parent))
from package_delivery import code_digest
ROOT=Path(__file__).resolve().parents[1]
DEST=ROOT/'docs/Radar_Solar_Relatorio_Tecnico.pdf'
TMP=ROOT/'tmp/pdfs';TMP.mkdir(parents=True,exist_ok=True)
for asset in ['brand','symbol']:
 image=PILImage.open(ROOT/f'app/src/main/res/drawable/{asset}.png').convert('RGB');image.thumbnail((650,650));image.save(TMP/f'{asset}-report.jpg',quality=91,optimize=True)
NAVY=colors.HexColor('#06101E');CYAN=colors.HexColor('#19DCF5');AMBER=colors.HexColor('#FFA12B');INK=colors.HexColor('#15283C');MUTED=colors.HexColor('#486176');PALE=colors.HexColor('#EAF2F7')
fonts=Path('/System/Library/Fonts/Supplemental')
if (fonts/'Arial.ttf').exists():
 pdfmetrics.registerFont(TTFont('Radar',str(fonts/'Arial.ttf')));pdfmetrics.registerFont(TTFont('RadarBold',str(fonts/'Arial Bold.ttf')))
else:
 fonts=Path('/usr/share/fonts/truetype/dejavu');pdfmetrics.registerFont(TTFont('Radar',str(fonts/'DejaVuSans.ttf')));pdfmetrics.registerFont(TTFont('RadarBold',str(fonts/'DejaVuSans-Bold.ttf')))
pdfmetrics.registerFontFamily('Radar',normal='Radar',bold='RadarBold',italic='Radar',boldItalic='RadarBold')
styles={
 'body':ParagraphStyle('body',fontName='Radar',fontSize=10.5,leading=15,textColor=INK,spaceAfter=10),
 'small':ParagraphStyle('small',fontName='Radar',fontSize=8.5,leading=12,textColor=MUTED,spaceAfter=7),
 'cell':ParagraphStyle('cell',fontName='Radar',fontSize=8.3,leading=11.2,textColor=INK),
 'headcell':ParagraphStyle('headcell',fontName='RadarBold',fontSize=8.5,leading=11.5,textColor=colors.white),
 'h1':ParagraphStyle('h1',fontName='RadarBold',fontSize=22,leading=27,textColor=NAVY,spaceAfter=18),
 'h2':ParagraphStyle('h2',fontName='RadarBold',fontSize=13,leading=18,textColor=INK,spaceBefore=8,spaceAfter=8),
 'caption':ParagraphStyle('caption',fontName='RadarBold',fontSize=9.5,leading=13,textColor=MUTED,spaceAfter=9),
 'cover':ParagraphStyle('cover',fontName='RadarBold',fontSize=30,leading=37,textColor=colors.white,alignment=TA_CENTER,spaceAfter=14),
 'coversub':ParagraphStyle('coversub',fontName='Radar',fontSize=18,leading=25,textColor=CYAN,alignment=TA_CENTER,spaceAfter=18),
 'coverbody':ParagraphStyle('coverbody',fontName='Radar',fontSize=11,leading=17,textColor=colors.white,alignment=TA_CENTER,spaceAfter=8),
}
class Doc(BaseDocTemplate):
 def afterFlowable(self,f):
  if isinstance(f,Paragraph) and hasattr(f,'section_title'):
   key='sec-'+str(self.page);self.canv.bookmarkPage(key);self.canv.addOutlineEntry(f.section_title,key,0,False);self.notify('TOCEntry',(0,f.section_title,self.page,key))
def page(c,doc):
 w,h=doc.pagesize;c.saveState()
 if doc.page==1:
  c.setFillColor(NAVY);c.rect(0,0,w,h,fill=1,stroke=0)
  c.setFillColor(CYAN);c.rect(0,h-12,w,12,fill=1,stroke=0)
 else:
  c.setStrokeColor(CYAN);c.setLineWidth(1.5);c.line(46,h-40,w-46,h-40)
  c.setFont('RadarBold',8);c.setFillColor(MUTED);c.drawString(46,h-31,'RADAR SOLAR  /  RELATÓRIO TÉCNICO')
  c.setFont('Radar',8);c.drawRightString(w-46,28,str(doc.page));c.drawString(46,28,'Alécio Vieira da Silva  •  Desenvolvimento de Dispositivos Móveis')
 c.restoreState()
doc=Doc(str(DEST),pagesize=(595.28,841.89),leftMargin=46,rightMargin=46,topMargin=57,bottomMargin=46,title='Radar Solar - Relatório técnico de desenvolvimento Android',author='Alécio Vieira da Silva')
doc.addPageTemplates(PageTemplate(id='main',frames=Frame(46,46,503.28,738.89,leftPadding=0,rightPadding=0,topPadding=0,bottomPadding=0),onPage=page))
story=[]
def p(t,style='body'):return Paragraph(t,styles[style])
def add(t,style='body'):story.append(p(t,style))
def section(t):
 story.append(PageBreak());h=p(t,'h1');h.section_title=t;story.append(h)
def sub(t):add(t,'h2')
def table(headers,rows,widths):
 data=[[p(escape(str(x)),'headcell') for x in headers]]+[[p(escape(str(x)).replace('\n','<br/>'),'cell') for x in row] for row in rows]
 t=Table(data,colWidths=widths,repeatRows=1,hAlign='LEFT');t.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,0),NAVY),('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),8),('RIGHTPADDING',(0,0),(-1,-1),8),('TOPPADDING',(0,0),(-1,-1),7),('BOTTOMPADDING',(0,0),(-1,-1),7),('ROWBACKGROUNDS',(0,1),(-1,-1),[colors.white,PALE]),('LINEBELOW',(0,0),(-1,0),2,CYAN),('LINEBELOW',(0,1),(-1,-1),.3,colors.HexColor('#CBD7E0'))]));story.append(t);story.append(Spacer(1,12))
def link(url,label=None):return '<link href="'+url+'" color="#07677B">'+escape(label or url)+'</link>'
def diagram(kind):
 d=Drawing(503,260 if kind=='architecture' else 170)
 def box(x,y,w,h,a,b=''):
  d.add(Rect(x,y,w,h,rx=8,ry=8,fillColor=PALE,strokeColor=MUTED,strokeWidth=.6));d.add(String(x+w/2,y+h/2+4,a,textAnchor='middle',fontName='RadarBold',fontSize=10,fillColor=NAVY))
  if b:d.add(String(x+w/2,y+h/2-12,b,textAnchor='middle',fontName='Radar',fontSize=8,fillColor=MUTED))
 def arrow(x1,y1,x2,y2):
  d.add(Line(x1,y1,x2,y2,strokeColor=MUTED,strokeWidth=1.3))
  import math
  a=math.atan2(y2-y1,x2-x1);L=7
  d.add(Polygon([x2,y2,x2-L*math.cos(a-.45),y2-L*math.sin(a-.45),x2-L*math.cos(a+.45),y2-L*math.sin(a+.45)],fillColor=MUTED,strokeColor=MUTED))
 if kind=='architecture':
  box(145,206,212,48,'Telas Compose','MainActivity.kt / RadarApp');box(145,128,212,48,'SolarViewModel','UiState + StateFlow + coroutines');box(155,52,192,46,'SolarRepository','Rede, cache, sessão e catálogo')
  arrow(251,206,251,176);arrow(251,128,251,98)
  box(0,2,135,78,'Room / SolarDao','Account + SavedEvent');box(368,2,135,78,'NASA / NOAA','HTTPS: JPEG + JSON')
  arrow(155,75,135,55);arrow(347,75,368,55)
  d.add(String(251,25,'Arquivos privados + SharedPreferences + assets JSON',textAnchor='middle',fontName='Radar',fontSize=8,fillColor=MUTED))
 else:
  labels=[('Consultar','NOAA / cache'),('Exibir alerta','texto original'),('Registrar','título + nota'),('Salvar','Room / conta'),('Listar','Salvos')]
  for i,(a,b) in enumerate(labels):
   box(i*103,70,90,62,a,b)
   if i<4:arrow(i*103+90,101,i*103+102,101)
  d.add(String(251,35,'A navegação para Salvos acontece após a confirmação do DAO.',textAnchor='middle',fontName='Radar',fontSize=9,fillColor=MUTED))
 story.append(d)
# Capa
story.append(Spacer(1,15));story.append(Image(str(TMP/'brand-report.jpg'),width=310,height=310))
add('Radar Solar','cover');add('Relatório técnico de<br/>desenvolvimento Android','coversub')
add('Alécio Vieira da Silva','coverbody');add('Disciplina: Desenvolvimento de Dispositivos Móveis<br/>Professor: Crispim Luiz Martins','coverbody');add('30 de novembro de 2026','coverbody')
add('<link href="https://github.com/alecioADS/RadarSolarMobile" color="#19DCF5">github.com/alecioADS/RadarSolarMobile</link>','coverbody')
add('Imagens solares, boletins de clima espacial<br/>e conhecimento científico em um app Android nativo.','coverbody')
# Sumário
story.append(PageBreak());add('Sumário','h1');toc=TableOfContents();toc.levelStyles=[ParagraphStyle('toc',fontName='Radar',fontSize=10,leading=15,leftIndent=0,firstLineIndent=0,spaceBefore=6,textColor=INK)];story.append(toc)
# Visão
section('1. Projeto e escopo')
add('O Radar Solar reúne a observação do Sol, a consulta de boletins oficiais e um diário de eventos por conta local. O objetivo é tornar acessíveis os dados de clima espacial e oferecer explicações que ajudem a interpretar termos encontrados nos boletins, sem converter uma previsão em condição atual confirmada.')
sub('Funções implementadas');add('Cadastro e login locais; painel Início; imagens AIA de 171 Å e 304 Å; lista expansível de boletins NOAA; formulário Registrar evento; lista Salvos e enciclopédia pesquisável offline. Há sete telas principais. O índice e os artigos são estados da seção Conhecimento, dentro de Início.')
sub('Identidade aplicada')
logo=Image(str(TMP/'brand-report.jpg'),width=160,height=160);symbol=Image(str(TMP/'symbol-report.jpg'),width=90,height=90)
t=Table([[logo,symbol,p('Marca completa em Login e Cadastro.<br/>Símbolo sem texto no ícone adaptativo, com margem de 24% para preservar o contorno.<br/><br/>Imagens fornecidas pelo autor do projeto.','body')]],colWidths=[175,105,223]);t.setStyle(TableStyle([('VALIGN',(0,0),(-1,-1),'MIDDLE')]));story.append(t)
palette=Table([[p('Marinho<br/>#06101E','headcell'),p('Superfície<br/>#13243A','headcell'),p('Ciano<br/>#19DCF5','cell'),p('Âmbar<br/>#FFA12B','cell'),p('Texto<br/>#F5F7FA','cell')]],colWidths=[100,100,100,100,103]);palette.setStyle(TableStyle([('BACKGROUND',(0,0),(0,0),NAVY),('BACKGROUND',(1,0),(1,0),colors.HexColor('#13243A')),('BACKGROUND',(2,0),(2,0),CYAN),('BACKGROUND',(3,0),(3,0),AMBER),('BACKGROUND',(4,0),(4,0),colors.HexColor('#F5F7FA')),('TOPPADDING',(0,0),(-1,-1),10),('BOTTOMPADDING',(0,0),(-1,-1),10)]));story.append(palette)
sub('Fora desta etapa');add('Edição, exclusão, notificações com o app fechado, autenticação remota e sincronização não foram implementadas. O cadastro é restrito ao aparelho; não há recuperação remota de senha.')
add('Repositório: '+link('https://github.com/alecioADS/RadarSolarMobile')+'. O link é visível também na versão impressa. A disponibilidade efetiva da publicação deve ser conferida no resumo da entrega.','small')
# Requisitos
section('2. Requisitos e evidências')
add('O material <b>06 - Hooks e trabalho</b>, página <b>17</b> (página física do PDF), parte de Cadastro/Login/Home e solicita mais quatro telas, com no mínimo um formulário, uma lista e uma API sendo usada. A capa do material identifica o professor Crispim Luiz Martins.')
add('O enunciado está num material de React Native. Esta implementação utiliza Android nativo com Kotlin e Compose, como definido no prompt do projeto. A aceitação dessa escolha pela disciplina não foi confirmada neste relatório.','small')
table(['Requisito','Onde aparece','Evidência / situação'],[
('Cadastro, Login e Início','AuthScreen e Home','Figuras 1, 2 e 3; teste documental: cadastro, senha inválida e login.'),
('Mais quatro telas','Sol, Alertas, Registrar evento, Salvos','Figuras 4 a 7; rotas sun, alerts, record e saved em ProtectedApp.'),
('Formulário','Registrar evento','Figura 6; validação de título no ViewModel e gravação pelo DAO.'),
('Lista','Alertas e Salvos','Figuras 5 e 7; linhas por boletim/evento. A implementação usa Column rolável, não LazyColumn.'),
('API utilizada','SolarRepository.bulletins() e sun()','HTTPS real implementado. Boletins reais conferidos no feed e exibidos em cache histórico no teste. Consulta ao vivo não comprovada no emulador desta sessão.'),
('Persistência por conta','Account, SavedEvent e SolarDao','DatabaseTest: isolamento e duplicata. Captura de evento após recriar a Activity e reabrir conexão Room.'),
('Conhecimento offline','assets/encyclopedia.json','Figuras 8 e 9; busca local e links oficiais. Retorno fixo testado após rolagem.')],[105,160,238])
sub('Fontes de comprovação');add('Código: <b>app/src/main/java/br/com/radarsolar/</b>. Testes: <b>app/src/test/</b> e <b>app/src/androidTest/</b>. Evidências visuais e registros sanitizados: <b>docs/evidencias/</b>. O fixture histórico NOAA existe somente em androidTest; não é dado de exemplo no fluxo normal.')
# Stack
section('3. Stack: aplicativo')
table(['Tecnologia / versão','Função','Local no projeto'],[
('Kotlin 1.9.24','Linguagem e plugins Android','build.gradle.kts; fontes .kt'),
('Jetpack Compose - BOM 2024.12.01','Interface declarativa','app/build.gradle.kts; MainActivity.kt'),
('Compilador Compose 1.5.14','Compilação dos composables com Kotlin 1.9.24','composeOptions'),
('Material 3 1.3.1 (BOM)','Tema, botões, cartões, campos, barras','MaterialTheme e componentes Material3'),
('Activity Compose 1.9.3','Activity hospedeira e BackHandler','MainActivity; activity-compose'),
('Navigation Compose 2.8.5','NavHost, rotas e pilhas internas','ProtectedApp'),
('Lifecycle ViewModel/Runtime Compose 2.8.7','Estado de tela e coleta com ciclo de vida','SolarViewModel; collectAsStateWithLifecycle'),
('Coroutines / Flow 1.7.3 (transitiva Lifecycle)','Rede em Dispatchers.IO; StateFlow e observação do banco','SolarViewModel.kt; Data.kt'),
('OkHttp 4.12.0','HTTPS, limites de tempo e respostas binárias','SolarRepository.client e fetch'),
('org.json - plataforma Android','JSONArray/JSONObject e catálogo local','Data.kt; não usa Retrofit nem Gson'),
('BitmapFactory + Compose Image - plataforma/BOM','Decodificar JPEG real e apresentar bitmap','SolarRepository.sun e Sun'),
('Room 2.6.1 + KSP 1.9.24-1.0.20','Banco SQLite local e DAO gerado','Account; SavedEvent; SolarDb; SolarDao'),
('PBKDF2-HMAC-SHA256 - APIs Java/Android','Hash de senha e salt; não é serviço de autenticação','Passwords; authenticate'),
('SharedPreferences - plataforma Android','Guardar apenas identificador de sessão','SolarRepository: session/setSession')],[157,175,171])
add('As versões de Compose UI/runtime são 1.7.6 e Material 3 é 1.3.1, conforme o BOM. APIs sem número independente pertencem à plataforma Android. Não há catálogo libs.versions.toml. As declarações de dependência ficam no Gradle do módulo app.','small')
section('4. Stack: build e testes')
table(['Componente','Versão / configuração','Evidência'],[
('Gradle Wrapper','8.13','gradle/wrapper/gradle-wrapper.properties e JAR'),
('Android Gradle Plugin','8.8.2','build.gradle.kts'),
('SDK Android','minSdk 26; compileSdk 35; targetSdk 35','app/build.gradle.kts'),
('Bytecode Kotlin e Java','JVM 17','kotlinOptions e compileOptions'),
('JDK para Gradle','21; ferramenta local Homebrew 21.0.12.1 e toolchain Temurin 21.0.13.1 disponível','JDK inspecionado e gradle-daemon-jvm.properties'),
('Android Studio','Rabbit 2 / 2026.2.2 Patch 1; build 262.10968.63.2622.16840690','product-info.json e logs do IDE'),
('Emulador','Medium Phone API 37.0, Android 17','Relatórios connectedDebugAndroidTest'),
('JUnit JVM','4.13.2; org.json de teste 20240303','SolarTest; app/build.gradle.kts'),
('AndroidX Test','runner 1.7.0; ext.junit 1.3.0','LaunchTest e DatabaseTest'),
('Espresso','3.7.0','Compatibilidade com InputManager do Android 17'),
('Compose UI Test','ui-test-junit4 e ui-test-manifest alinhados ao BOM','KnowledgeNavigationTest e DocumentationCaptureTest'),
('Pacote','br.com.radarsolar; versão 1.0, código 1; debug','defaultConfig e output-metadata.json')],[132,220,151])
sub('Comandos reproduzíveis');add('<font face="RadarBold">./gradlew assembleDebug testDebugUnitTest</font><br/><font face="RadarBold">./gradlew connectedDebugAndroidTest</font>')
add('O Gradle foi executado por tarefa equivalente no Android Studio, pois o terminal desta sessão não podia abrir os sockets locais do Gradle/ADB. O primeiro build requer internet. O ZIP exclui local.properties e configurações pessoais; o Android Studio deve localizar o SDK da máquina do professor.')
# Architecture
section('5. Arquitetura real e fluxo')
add('A organização segue MVVM em um único pacote, <b>br.com.radarsolar</b>. Há separação por arquivos e responsabilidades, sem módulos de domínio, injeção de dependência ou subpacotes adicionais.')
diagram('architecture');add('Diagrama 1 - Responsabilidades e conexões reais do projeto. O DAO é acessado pelo ViewModel por meio da instância exposta pelo repositório.','caption')
add('<b>MainActivity.kt</b>: telas e navegação. <b>SolarViewModel.kt</b>: ações, validações, jobs e UiState. <b>Data.kt</b>: modelos, DAO, Room, senha, HTTP, cache e catálogo. O repositório é construído no ViewModel; não existe uma camada use case independente.')
diagram('flow');add('Diagrama 2 - Boletim consultado ou recuperado do cache até o evento persistido.','caption')
# Data
section('6. Contas, eventos e sessão')
table(['Modelo','Campos relevantes','Responsabilidade'],[
('Account','id; name; email; salt; hash','Índice único de e-mail; nome e e-mail normalizados/validados no ViewModel.'),
('SavedEvent','id; accountId; title; note; product; issued; message','Snapshot do boletim, anotação e vínculo lógico com a conta.'),
('Bulletin','product; issued; message; type/scale/title derivados','Preserva o original NOAA; deriva rótulos sem traduzir o boletim.'),
('RemoteData<T>','value; consulted; cached','Distingue consulta e dado anterior no disco.'),
('Article','id; title; category; summary; sections; sources; related; keywords','Estrutura local do conteúdo editorial e da busca.')],[95,225,183])
sub('Cadastro e proteção das senhas');add('O cadastro exige nome com ao menos dois caracteres, e-mail válido, senha com oito caracteres ou mais e confirmação igual. E-mails duplicados são recusados. Passwords usa PBKDF2-HMAC-SHA256 com 210.000 iterações, salt aleatório de 16 bytes e hash de 256 bits. A comparação usa MessageDigest.isEqual; senha em texto puro não é gravada no banco ou nas preferências.')
sub('Sessão e isolamento');add('SharedPreferences guarda o ID da conta. Ao iniciar, o ViewModel procura esse ID no Room. Ao sair, grava zero e cancela a observação dos eventos. A interface autenticada é recriada por chave de conta, impedindo o retorno à sessão anterior pela pilha de autenticação.')
sub('Integridade e limites');add('A consulta de Salvos filtra accountId. Não há chave estrangeira Room declarada: o vínculo é lógico e é preenchido pelo ViewModel com a conta ativa. O índice único (accountId, product, issued) e o estado busy evitam duplicação por toque repetido. O callback de sucesso só ocorre após o DAO retornar. O banco não utiliza criptografia adicional; fica no armazenamento privado do aplicativo e o backup Android está desativado.')
# Integrations
section('7. Fontes oficiais e estados de rede')
sub('NASA / SDO / AIA');add('Endpoints JPEG de 1024 px:<br/>'+link('https://sdo.gsfc.nasa.gov/assets/img/latest/latest_1024_0171.jpg')+'<br/>'+link('https://sdo.gsfc.nasa.gov/assets/img/latest/latest_1024_0304.jpg'))
add('A resposta é lida como bytes, validada com BitmapFactory e exibida por Image. O canal é selecionado pelo usuário; não há recoloração. O crédito apresentado é <b>NASA/SDO e equipe AIA</b>. O app mostra <b>Consultada em</b>, pois não extrai um metadado confiável de captura do JPEG. Não inventa um horário de aquisição.')
sub('NOAA / SWPC');add('Endpoint JSON: '+link('https://services.swpc.noaa.gov/products/alerts.json'))
add('Formato conferido: array de objetos com <b>product_id</b>, <b>issue_datetime</b> e <b>message</b>. O parser mantém código, emissão e original em inglês e ordena a emissão de forma decrescente. A escala G/S/R só aparece se o texto contiver um campo NOAA Scale explícito. Warning e Watch são rotulados como previsão; Cancel como cancelamento. A validade deve ser lida no original, não inferida da data de emissão.')
table(['Estado','Tratamento implementado'],[
('Carregando','Indicador e ação de atualização desabilitada; estado em StateFlow.'),
('Sem dados','Mensagem de ausência de boletins para array JSON vazio.'),
('Falha sem cache','Indisponibilidade e Tentar novamente; sem dados fictícios.'),
('Falha com cache','Recupera arquivo privado e exibe cache e última consulta.'),
('Conexão lenta','Timeouts: conexão 15 s, leitura 25 s, chamada total 40 s.'),
('Atualização manual','Header Cache-Control: no-cache; nova consulta sem cache HTTP persistente.'),
('Offline','Boletins/imagens previamente consultados podem reaparecer do disco. Eventos Room e catálogo não dependem da fonte remota.')],[110,393])
add('Os horários exibidos são UTC. Nas capturas desta entrega, a NASA falhou e os boletins vieram de cache real histórico fornecido exclusivamente pelo teste. Isso não comprova uma consulta online bem-sucedida nessa sessão.','small')
# editorial
section('8. Conhecimento e navegação')
add('O catálogo <b>app/src/main/assets/encyclopedia.json</b> contém dez artigos próprios em português, distribuídos nas categorias O Sol, Fenômenos solares, Impactos na Terra, Monitoramento e História. O índice oferece busca por títulos, texto e palavras-chave, além de glossário e relacionados.')
add('A busca remove marcas diacríticas e converte o texto para minúsculas com Locale.ROOT; por isso “ejeção” e “ejecao” são equivalentes. O arquivo é lido com org.json em Dispatchers.IO. Não há consulta remota para pesquisar ou ler os artigos; os links externos das referências exigem internet.')
sub('Mapa de navegação')
table(['Origem','Destino / retorno'],[
('Login','Cadastro; login válido abre área autenticada.'),
('Área autenticada','Barra inferior: Início, Sol, Alertas e Salvos.'),
('Alertas','Salvar evento abre Registrar evento; gravação confirmada abre Salvos.'),
('Início / Conhecimento','Explorar enciclopédia abre índice; Ler artigo abre leitura no próprio Início.'),
('Artigo','Botão fixo Voltar ao índice; relacionados abrem outro artigo.'),
('Índice','Botão fixo Voltar ao início; Android Voltar respeita os estados internos.'),
('Sair','Encerra sessão e retorna ao login sem acesso à pilha protegida.')],[137,366])
sub('Conteúdo e referências');add('Há artigos sobre camadas/ciclo solar, flares e reconexão, CME, vento e partículas, tempestades/auroras, impactos no Brasil, monitoramento, linha do tempo, comparativo e glossário. Cada artigo apresenta fontes oficiais. O conteúdo contextualiza os boletins; não produz alertas novos.')
add('Exemplos de fontes editoriais: '+link('https://sdo.gsfc.nasa.gov/data/','NASA SDO')+'; '+link('https://www.spaceweather.gov/noaa-scales-explanation','NOAA - escalas')+'; '+link('https://www.gov.br/inpe/pt-br/area-conhecimento/engenharia-e-ciencias-espaciais/cgce/ciencia-espacial/clima-espacial','INPE - clima espacial')+'.')
# screenshots one/page
figures=[
('01_cadastro','9. Telas: Cadastro','Figura 1 - Cadastro local','Campos nome, e-mail, senha e confirmação. A conta exibida usa example.com e foi criada apenas para demonstração. A senha está mascarada.','Validações: nome, formato do e-mail, senha mínima, confirmação e duplicidade. A marca completa aparece sem distorção.'),
('02_login','10. Telas: Login','Figura 2 - Entrada por credenciais','Tela real antes do preenchimento, com acesso ao cadastro. Login bem-sucedido abre a área autenticada.','O teste também forneceu uma senha inválida e verificou a mensagem compreensível; veja 10_login_invalido.png nas evidências.'),
('03_inicio','11. Telas: Início','Figura 3 - Painel principal','Marca, nome da conta de demonstração, resumo do último boletim e atalhos. Conhecimento aparece abaixo no conteúdo rolável.','O boletim está sinalizado como cache, com consulta anterior e data de emissão em UTC. O registro não representa condição atual confirmada.'),
('04_sol_171','12. Telas: Sol agora','Figura 4 - Canal 171 Å e falha da fonte','Alternância entre 171 Å e 304 Å, crédito NASA/SDO e equipe AIA e ação Tentar novamente.','Nesta sessão do emulador a imagem não carregou. Esta figura comprova o estado de falha real, não uma imagem solar recebida. O segundo canal foi capturado em 04b_sol_304.png.'),
('05_alertas','13. Telas: Alertas','Figura 5 - Boletins reais em cache','Lista com código do produto, tipo, data de emissão, escala quando identificada e acesso ao original e ao registro.','Foi usada uma cópia real do feed NOAA consultada anteriormente. O teste coloca esse arquivo no cache privado, fora do fluxo normal. A interface identifica a origem em cache; o original expandido está em 05b_boletim_original.png.'),
('06_registrar_evento','14. Telas: Registrar evento','Figura 6 - Formulário ligado ao boletim','Título e anotação preenchidos; os dados do boletim original ficam disponíveis para conferência.','O teste registra uma anotação acadêmica e salva. O título é validado pelo ViewModel. A confirmação depende da resposta de gravação do Room.'),
('07_salvos','15. Telas: Salvos','Figura 7 - Diário da conta','Evento salvo com título, data do boletim e anotação. A expansão permite reler o original sem consultar a API.','O vínculo com a conta está persistido no Room. O teste recriou a Activity e abriu uma nova conexão ao banco para conferir o mesmo registro.'),
('08_enciclopedia_busca','16. Conhecimento: índice e busca','Figura 8 - Pesquisa local por CME','Índice da enciclopédia com busca, categorias, resumos e ação de leitura.','O catálogo está empacotado no APK. Voltar ao início fica fixo no topo, mesmo quando a lista é rolada.'),
('09_artigo_cme','17. Conhecimento: leitura','Figura 9 - Artigo sobre ejeção de massa coronal','Leitura em estado da própria tela Início, com navegação inferior preservada.','O texto explica o mecanismo, o trajeto e o campo magnético da CME e contém relacionados e referências oficiais. Voltar ao índice permanece no topo.')]
for stem,title,caption,description,note in figures:
 section(title)
 img=ROOT/'docs/evidencias'/f'{stem}.png'
 if img.exists():
  raw=PILImage.open(img).convert('RGB');jpg=TMP/f'{stem}.jpg';raw.save(jpg,quality=87,optimize=True)
  pic=Image(str(jpg),width=252,height=560)
  notes=[p(description),Spacer(1,10),p('O que a figura demonstra','h2'),p(note),Spacer(1,10),p('Captura real de teste instrumentado no emulador Medium Phone API 37.0 (Android 17). Sem montagem de interface e sem dados pessoais.','small')]
  t=Table([[pic,notes]],colWidths=[269,234]);t.setStyle(TableStyle([('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),0),('RIGHTPADDING',(0,0),(-1,-1),10)]));story.append(t)
 else:
  add('Não foi possível produzir a captura desta tela no ambiente disponível.','h2');add(description);add('Limitação registrada: a figura não é substituída por um desenho ou imagem fictícia. A tela pode ser conferida no código e no roteiro do APK.')
 add(caption,'caption')
# Validation
section('18. Validação, resultados e limites')
add('Ambiente de teste: Android Studio Rabbit 2 em macOS ARM64, Gradle 8.13 e emulador Medium Phone API 37.0, Android 17. O autor também informou que o APK abriu e executou sem problemas em seu dispositivo; modelo e versão desse dispositivo não foram informados, e esse relato não substitui os testes descritos abaixo.')
table(['Verificação','Resultado e evidência'],[
('Build debug','Tarefa equivalente assembleDebug pelo Android Studio. APK gerado do código documentado; empacotamento inclui checksum externo.'),
('5 testes unitários','Senha/salt, escala explícita, previsão/cancelamento, parser/ordenação e UTC/busca. Relatório de JUnit preservado.'),
('4 testes instrumentados anteriores','Room por conta/duplicata; abertura; retorno fixo no artigo e no índice após rolagem. Sem falhas na execução registrada.'),
('Teste documental','Cadastro, login inválido/válido, navegação, gravação de boletim real histórico, consulta do registro, recriação da Activity e leitura da enciclopédia.'),
('Catálogo offline','tools/check_catalog.py valida estrutura, dez artigos, cinco categorias, links HTTPS e relacionados existentes.'),
('Rede NASA','Falha observada em 171 e 304 Å. Não comprovado carregamento de imagens online na sessão de captura.'),
('Rede NOAA','Falha no emulador; cache histórico real usado no teste. Não comprovada consulta remota ao vivo nessa sessão.'),
('Persistência','Evento consultado por nova conexão Room e após recriação da Activity. Não foi executado um teste de morte integral do processo seguido de relançamento.'),
('Falha/offline','Estado de indisponibilidade sem imagem e cache NOAA observados. Não foi feito teste controlado desligando todas as interfaces de rede do dispositivo.')],[125,378])
add('O teste de captura não substitui testes de acessibilidade ou de todos os tamanhos de fonte. Tela pequena, rotação durante a edição, retorno após encerramento de sessão e cache solar com imagem previamente carregada precisam de validação ampliada. A documentação apresenta esses pontos como limites, não como testes aprovados.','small')
sub('Conclusão');add('O APK demonstra autenticação local, navegação, persistência do diário por conta e conhecimento solar local. O acesso a dados operacionais continua dependente da disponibilidade das fontes e da rede. A entrega diferencia dados históricos, previsões e condições atuais para evitar interpretações indevidas.')
# reproduction
section('19. Como reproduzir a demonstração')
for title,text in [
('1. Abrir o projeto','Descompacte Radar_Solar_Projeto_Android_Studio.zip e abra a pasta RadarSolar no Android Studio. Selecione JDK 21 e SDK 35. O primeiro Gradle Sync requer internet. local.properties não é distribuído; o IDE deve localizar o SDK.'),
('2. Instalar e entrar','Instale Radar_Solar.apk em Android 8.0 ou superior. É um build de debug, sem finalidade de publicação em loja. Crie uma conta local e entre. Se já existir assinatura incompatível de outro build, evite desinstalar sem antes considerar que os dados locais serão removidos.'),
('3. Ver o Sol e um boletim','Abra Sol e alterne os canais. Atualize Alertas, expanda um boletim e confira data, tipo e validade. A consulta atual requer internet. Se houver cache, a interface o sinaliza.'),
('4. Registrar uma observação','No boletim, toque Salvar evento. Preencha título e anotação, salve e confira em Salvos. Abra o original salvo. Trocar de conta mostra outra lista.'),
('5. Explicar um conceito','Em Início, abra Conhecimento, pesquise CME e leia o artigo e seus relacionados. Use Voltar ao índice e Voltar ao início. A leitura editorial é local.'),
('6. Reproduzir as capturas','As instruções em docs/CAPTURAS.md executam o teste documental com um fixture NOAA real e histórico restrito a androidTest. Não há conta de demonstração fixa no APK normal.')]:
 sub(title);add(text)
sub('Arquivos da entrega');add('Relatório em <b>docs/Radar_Solar_Relatorio_Tecnico.pdf</b> e na pasta entrega-professor. Código em ZIP portável e APK debug na mesma pasta. O manifesto CONFERENCIA.json fornece hashes de integridade da cópia local.')
add('Repositório: '+link('https://github.com/alecioADS/RadarSolarMobile')+'<br/>Release planejada: '+link('https://github.com/alecioADS/RadarSolarMobile/releases/tag/v1.0.0-entrega'))
# references
section('20. Referências e rastreabilidade')
refs=[
('Material da disciplina','06 - Hooks e trabalho, p. 17. Professor Crispim Luiz Martins. Arquivo fornecido no pacote ORIENTACOES. A capa de 001 - Primeiro dia de aula também identifica o professor.'),
('NASA SDO','https://sdo.gsfc.nasa.gov/data/'),('Acesso às imagens SDO','https://sdo.gsfc.nasa.gov/data/bestpractice.php'),
('NOAA - boletins JSON','https://services.swpc.noaa.gov/products/alerts.json'),('NOAA - produtos','https://www.spaceweather.gov/products/alerts-watches-and-warnings'),
('NOAA - escalas','https://www.spaceweather.gov/noaa-scales-explanation'),('NOAA - CME','https://www.spaceweather.gov/phenomena/coronal-mass-ejections'),
('NASA - atividade solar','https://www.nasa.gov/learning-resources/for-kids-and-students/how-does-the-sun-behave/'),
('INPE - clima espacial','https://www.gov.br/inpe/pt-br/area-conhecimento/engenharia-e-ciencias-espaciais/cgce/ciencia-espacial/clima-espacial'),
('AndroidX Test - versões e compatibilidade','https://developer.android.com/jetpack/androidx/releases/test')]
for label,value in refs:
 add('<b>'+escape(label)+'</b><br/>'+(link(value) if value.startswith('https:') else escape(value)),'small')
sub('Origem das evidências');add('Capturas: teste DocumentationCaptureTest, executado no app real por AndroidJUnitRunner e Compose UI Test. A imagem do sistema é obtida por UiAutomation.takeScreenshot; não se trata de Preview. Arquivos em docs/evidencias incluem a origem e a data de consulta do feed NOAA preservado. Capturas adicionais documentam senha inválida, o segundo canal e persistência.','small')
sub('Impressão digital do código documentado');add(code_digest(),'small');add('SHA-256 calculado sobre app, recursos, configurações Gradle e wrapper, em ordem estável. README, ferramentas e documentação ficam fora desse hash para evitar dependência circular. O hash não é a assinatura Android. A release da CI pode ter assinatura de debug distinta da cópia local.','small')
add('Instituição, turma e matrícula não foram confirmadas nos materiais consultados. Esses dados ficam pendentes no resumo da entrega, sem preenchimento inventado. A autoria/origem da textura da marca fornecida não foi informada; as imagens solares consultadas pelo app usam crédito NASA/SDO e equipe AIA.','small')
doc.multiBuild(story)
print(DEST)
