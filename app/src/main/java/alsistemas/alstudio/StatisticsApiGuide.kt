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
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Como obter as APIs") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Prepare as credenciais nos portais oficiais. Nesta versão somente a configuração Gemini existente está disponível; as integrações de estatísticas ainda serão implementadas.")
            Text("1. Google Gemini", fontWeight = FontWeight.Bold)
            Text("Entre no Google AI Studio com sua conta Google, abra a seção de chaves de API, selecione/crie um projeto e gere ou copie sua chave. Volte ao ALStudio e abra Configurar Gemini para adicionar e testar a chave. Confira cotas e cobrança antes de usar. Não compartilhe a chave.")
            OutlinedButton(onClick = { open("https://aistudio.google.com/apikey") }, modifier = Modifier.fillMaxWidth()) { Text("Google AI Studio") }
            Button(onClick = openGemini, modifier = Modifier.fillMaxWidth()) { Text("Configurar Gemini no ALStudio") }
            HorizontalDivider()
            Text("2. YouTube", fontWeight = FontWeight.Bold)
            Text("No Google Cloud Console, crie ou selecione um projeto. Em APIs e serviços → Biblioteca, ative YouTube Data API v3. Em Credenciais, crie uma chave de API restrita a esse serviço para dados públicos. Para métricas privadas, habilite YouTube Analytics API e prepare a autorização OAuth 2.0. A chave pública não libera receitas nem retenção.")
            OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/library") }, modifier = Modifier.fillMaxWidth()) { Text("Google Cloud Console") }
            TextButton(onClick = { open("https://developers.google.com/youtube/data/guides/authentication?hl=pt-br") }) { Text("Documentação Data API") }
            TextButton(onClick = { open("https://developers.google.com/youtube/reporting/guides/authorization") }) { Text("Documentação Analytics / OAuth") }
            HorizontalDivider()
            Text("3. Facebook / Instagram", fontWeight = FontWeight.Bold)
            Text("Crie um aplicativo no Meta for Developers. Para Facebook, autorize uma página que você administra e obtenha um token de página com as permissões necessárias para Insights. Para Instagram, consulte os requisitos de conta profissional e permissões da integração escolhida. A aprovação da Meta pode ser necessária.")
            OutlinedButton(onClick = { open("https://developers.facebook.com/apps/") }, modifier = Modifier.fillMaxWidth()) { Text("Meta for Developers") }
            TextButton(onClick = { open("https://developers.facebook.com/docs/insights/overview") }) { Text("Documentação Insights") }
            HorizontalDivider()
            Text("4. TikTok", fontWeight = FontWeight.Bold)
            Text("Cadastre um aplicativo no portal de desenvolvedores. Solicite Login Kit e Display API, incluindo as permissões user.info.basic, user.info.stats e video.list conforme os dados necessários. Autorize sua conta via OAuth após aprovação. Nem toda métrica privada é oferecida.")
            OutlinedButton(onClick = { open("https://developers.tiktok.com/docs/en/display-api-get-started") }, modifier = Modifier.fillMaxWidth()) { Text("Guia oficial TikTok") }
            HorizontalDivider()
            Text("5. Kwai e Clapper", fontWeight = FontWeight.Bold)
            Text("Não há integração direta confirmada neste módulo. Por enquanto, use os números exibidos no painel de criador e registre os totais manualmente. A leitura de capturas e pesquisa Gemini serão etapas posteriores.")
            Text("Não envie senhas, tokens ou chaves para o Gemini. A pesquisa pública pode apresentar números arredondados ou atrasados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } })
}
