package alsistemas.uaicortes.music

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable internal fun AcousticSettingsDialog(context: Context, onClose: () -> Unit) {
    val initial=remember { AcousticMusic.keys(context) }
    var app by remember { mutableStateOf(initial.app) }
    var user by remember { mutableStateOf(initial.user) }
    var error by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest=onClose,title={Text("AcoustID")},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Configuração opcional para identificar pelo áudio. Uso gratuito não comercial. A pesquisa por nome não precisa de chaves.",style=MaterialTheme.typography.bodySmall)
        OutlinedTextField(value=app,onValueChange={app=it},label={Text("Chave do aplicativo")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=user,onValueChange={user=it},label={Text("Chave do usuário")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
        Text("A chave do usuário será obrigatória para consultas a partir de 01/01/2027. Ambas ficam nas preferências privadas deste aparelho.",style=MaterialTheme.typography.bodySmall)
        TextButton(onClick={runCatching { context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://acoustid.org/webservice"))) }}) { Text("Como obter as chaves gratuitas") }
        if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error)
    }},confirmButton={Button(onClick={try { AcousticMusic.saveKeys(context,app.trim(),user.trim()); onClose() } catch(e:Exception){error=e.message.orEmpty()} }) { Text("Salvar") }},dismissButton={TextButton(onClick=onClose){Text("Cancelar")}})
}

@Composable internal fun IdentificationDialog(context: Context, count: Int, busy: Boolean, onClose: () -> Unit, onConfigure: () -> Unit, onStart: (String) -> Unit) {
    var mode by remember { mutableStateOf(AcousticRules.TEXT) }
    val available=remember { NativeFingerprint.available }
    val configured=remember { AcousticMusic.keys(context).configured }
    AlertDialog(onDismissRequest=onClose,title={Text("Identificar $count músicas")},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            RadioButton(selected=mode==AcousticRules.TEXT,onClick={mode=AcousticRules.TEXT})
            Column { Text("Por nome e tags");Text("MusicBrainz · sem cadastro",style=MaterialTheme.typography.bodySmall) }
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            RadioButton(selected=mode==AcousticRules.AUDIO,onClick={mode=AcousticRules.AUDIO},enabled=available)
            Column { Text("Pelo áudio");Text("Chromaprint + AcoustID",style=MaterialTheme.typography.bodySmall) }
        }
        if(!available) Text("Motor acústico indisponível nesta instalação.",color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
        if(mode==AcousticRules.AUDIO) {
            Text("Calcula localmente a impressão digital dos primeiros 120 segundos e envia apenas essa impressão e a duração ao AcoustID. Os identificadores encontrados são consultados no MusicBrainz. O arquivo de áudio não é enviado.",style=MaterialTheme.typography.bodySmall)
            if(!configured) Text("Configure as chaves gratuitas antes de iniciar.",color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
            TextButton(onClick=onConfigure){Text("Configurar AcoustID")}
        } else Text("Envia título, artista ou termos do nome ao MusicBrainz.",style=MaterialTheme.typography.bodySmall)
        Text("A fila funciona em segundo plano. Nada será alterado sem revisão. Uma nova pesquisa substitui as sugestões anteriores; a fila de arquivos é preservada.",style=MaterialTheme.typography.bodySmall)
    }},confirmButton={Button(enabled=!busy&&(mode==AcousticRules.TEXT||available&&configured),onClick={onStart(mode)}){Text("Pesquisar")}},dismissButton={TextButton(onClick=onClose){Text("Cancelar")}})
}
