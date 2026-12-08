package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable internal fun StatisticsApiGuide(onDismiss: () -> Unit, openGemini: () -> Unit) {
    val context = LocalContext.current
    fun open(url: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: Exception) { Toast.makeText(context, "Não foi possível abrir o navegador.", Toast.LENGTH_SHORT).show() }
    }
    StatsCompactDialog("Como obter as APIs", onDismiss) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Prepare as credenciais nos portais oficiais. A pesquisa pública e a consulta por URL com Gemini já estão disponíveis. A configuração e o teste da API oficial do YouTube já estão disponíveis em Canais → engrenagem → Conexões de APIs. A coleta oficial do canal já está disponível.")
            Text("1. Google Gemini", fontWeight = FontWeight.Bold)
            Text("Entre no Google AI Studio com sua conta Google, abra a seção de chaves de API, selecione/crie um projeto e gere ou copie sua chave. Volte ao ALStudio e abra Configurar Gemini para adicionar e testar a chave. Confira cotas e cobrança antes de usar. Em Canais, cadastre o link do canal, toque em Pesquisar canais, escolha o modelo e confirme. Google Search pode exigir faturamento ativo e cobrar por consultas além dos tokens. Não compartilhe a chave.")
            OutlinedButton(onClick = { open("https://aistudio.google.com/apikey") }, modifier = Modifier.fillMaxWidth()) { Text("Google AI Studio") }
            Button(onClick = openGemini, modifier = Modifier.fillMaxWidth()) { Text("Configurar Gemini no ALStudio") }
            TextButton(onClick = { open("https://ai.google.dev/gemini-api/docs/google-search") }) { Text("Guia Google Search") }
            Text("Consulta por URL: em Pesquisar canais, escolha Consulta pelo link e confirme. O Gemini usa a URL pública já cadastrada, sem outra chave. O acesso pode vir de cache; login, bloqueios e redirecionamentos podem impedir a leitura. Se a API não confirmar a leitura, tente Google Search ou registro manual. O conteúdo consultado pode consumir tokens.")
            TextButton(onClick = { open("https://ai.google.dev/gemini-api/docs/generate-content/url-context") }) { Text("Guia URL Context") }
            TextButton(onClick = { open("https://ai.google.dev/gemini-api/docs/pricing") }) { Text("Preços e cotas Gemini") }
            HorizontalDivider()
            Text("2. YouTube", fontWeight = FontWeight.Bold)
            Text("No Google Cloud Console, crie ou selecione um projeto. Em APIs e serviços → Biblioteca, ative YouTube Data API v3. Em Credenciais, crie uma chave de API restrita a esse serviço para dados públicos. Para métricas privadas, habilite YouTube Analytics API e prepare a autorização OAuth 2.0. A chave pública não libera receitas nem retenção. No ALStudio, abra Canais → engrenagem → Conexões de APIs → YouTube Data API, cole a chave, informe @canal ou ID, toque em Testar conexão (botão Testar) e confira o nome retornado. Salve a chave separadamente. Para restringir ao Android, confira o pacote e SHA-1 exibidos. Cadastre o endereço /@canal ou /channel/UC… no perfil YouTube. No painel, selecione YouTube e toque no ícone Atualizar, consulte, confira o ID e confirme o salvamento. Inscritos públicos são arredondados; vídeos privados e não listados não entram na contagem. Histórico oficial temporário de até 30 dias, separado dos registros manuais. Com o canal vinculado e a chave salva, Visão geral e Vídeos usam a mesma coleta pública de até 500 vídeos e 21 chamadas. Histórico de até 10 coletas temporárias; miniaturas automáticas.")
            Text("Após vincular o ID do canal, Canais atualiza os totais públicos quando o cache vence (1 hora por padrão). Na engrenagem → Sincronização, ajuste o intervalo, Wi-Fi e segundo plano opcional para uma conta. A atualização manual respeita uma pausa mínima de um minuto; o Android pode adiar o agendamento. A lista de vídeos também usa esse intervalo em Canais e, na conta escolhida para segundo plano, em uma coleta pública independente. Visão geral e Vídeos compartilham a mesma coleta. Outras redes continuam sob consulta explícita. Analytics tenta autorização de leitura existente automaticamente ao abrir ou mudar período/tipo; se necessário, autorize manualmente.")
            Text("Comentários: após vincular o canal e salvar a chave, abra Canais → Comentários para carregar automaticamente a primeira página. O botão atualizar permite repetir a consulta. Consulte os comentários públicos do canal ou de um vídeo, com até cinco páginas de 50 registros por consulta. Busca e filtros atuam somente nos itens carregados. A leitura pública usa a chave configurada; responder e moderar requer autorização em Canais → Configurações → Permissões do YouTube e confirmação individual. Os dados ficam apenas em memória.")
            TextButton(onClick = { open("https://developers.google.com/youtube/v3/docs/commentThreads/list?hl=pt-br") }) { Text("Documentação de comentários") }
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/library") }, modifier = Modifier.fillMaxWidth()) { Text("Google Cloud Console") }
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/credentials") }, modifier = Modifier.fillMaxWidth()) { Text("Criar chave no Google Cloud") }
            TextButton(onClick = { open("https://developers.google.com/youtube/data/guides/authentication?hl=pt-br") }) { Text("Documentação Data API") }
            Text("Analytics: ative a API, configure consentimento OAuth, crie cliente Android com pacote e SHA-1 da instalação e adicione sua conta como usuário de teste, se necessário. Depois de vincular o canal, configure a autorização em Permissões do YouTube. Analytics consulta automaticamente quando autorizado, com período padrão de 90 dias, opções de 7 e 28 dias e datas personalizadas; somente leitura; dados e token ficam em memória. Não requer chave Gemini nem segredo OAuth web.")
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/library/youtubeanalytics.googleapis.com") }, modifier = Modifier.fillMaxWidth()) { Text("Ativar YouTube Analytics") }
            OutlinedButton(onClick = { open("https://console.cloud.google.com/auth/clients") }, modifier = Modifier.fillMaxWidth()) { Text("Criar cliente OAuth Android") }
            TextButton(onClick = { open("https://developers.google.com/youtube/reporting/guides/authorization") }) { Text("Documentação Analytics / OAuth") }
            HorizontalDivider()
            Text("3. Facebook / Instagram", fontWeight = FontWeight.Bold)
            Text("Crie um aplicativo no Meta for Developers. Para Facebook, abra Canais → engrenagem → Conexões de APIs → Facebook. Crie um app Meta e gere um token de usuário no Graph API Explorer com pages_show_list, pages_read_engagement e read_insights. Consulte /me/accounts?fields=id,name,access_token e copie o ID e token da Página administrada. Teste, confira o nome e confirme o salvamento. Consulte seguidores e visualizações de conteúdo/visualizadores únicos em períodos de 7 ou 28 dias. Os relatórios ficam em memória, sem somar aos totais manuais. O token pode expirar. Não use token de app nem App Secret. Para Instagram, consulte os requisitos de conta profissional e permissões da integração escolhida. A aprovação da Meta pode ser necessária.")
            OutlinedButton(onClick = { open("https://developers.facebook.com/apps/") }, modifier = Modifier.fillMaxWidth()) { Text("Meta for Developers") }
            OutlinedButton(onClick = { open("https://developers.facebook.com/tools/explorer/") }, modifier = Modifier.fillMaxWidth()) { Text("Graph API Explorer") }
            TextButton(onClick = { open("https://developers.facebook.com/docs/insights/overview") }) { Text("Documentação Insights") }
            HorizontalDivider()
            Text("4. TikTok", fontWeight = FontWeight.Bold)
            Text("Cadastre um aplicativo no portal de desenvolvedores. Solicite Login Kit e Display API, incluindo user.info.basic, user.info.profile, user.info.stats e video.list. Configure OAuth no seu backend e autorize sua conta. Troque o código pelo token no servidor, nunca no APK. Em Canais, cadastre @usuário e abra TikTok Display API; cole somente o access_token de usuário, teste a identidade e consulte até 200 vídeos públicos. Token e relatório ficam em memória. Login automático e renovação dependem de backend e não estão implementados. Nem toda métrica privada é oferecida.")
            OutlinedButton(onClick = { open("https://developers.tiktok.com/docs/en/display-api-get-started") }, modifier = Modifier.fillMaxWidth()) { Text("Guia oficial TikTok") }
            HorizontalDivider()
            Text("5. Kwai e Clapper", fontWeight = FontWeight.Bold)
            Text("Histórico de estatísticas: filtre a rede, origem e período; compare totais manuais ou de capturas revisadas. Coletas YouTube oficiais são exibidas sem indicadores derivados; relatórios privados continuam temporários.")
            Text("Não há integração direta confirmada neste módulo. Por enquanto, use os números exibidos no painel de criador e registre os totais manualmente. A pesquisa Gemini pode localizar dados públicos; use Importar captura na área Gemini ou nos detalhes do perfil. Selecione um print PNG/JPEG/WebP de até 6 MB, autorize o envio ao Gemini, revise os totais exatos e informe a data/hora real do print antes de salvar. Valores abreviados, por período e métricas por vídeo permanecem no relatório temporário; não entram nos totais. Recorte informações privadas antes do envio.")
            Text("Não envie senhas, tokens ou chaves para o Gemini. A pesquisa pública pode apresentar números arredondados ou atrasados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
