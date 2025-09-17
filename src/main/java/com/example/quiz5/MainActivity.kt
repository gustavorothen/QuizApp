package com.example.quiz5

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray

data class Pergunta(val texto: String, val opcoes: List<String>, val respostaCorreta: Int, val imagem: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuizApp() }
    }
}

fun carregarPerguntas(context: Context): List<Pergunta> {
    val json = context.assets.open("perguntas.json").bufferedReader().use { it.readText() }
    val array = JSONArray(json)
    val lista = mutableListOf<Pergunta>()
    for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val opcoes = obj.getJSONArray("opcoes")
        val listaOpcoes = List(opcoes.length()) { j -> opcoes.getString(j) }
        lista.add(
            Pergunta(
                obj.getString("texto"),
                listaOpcoes,
                obj.getInt("respostaCorreta"),
                obj.getString("imagem")
            )
        )
    }
    return lista
}

@Composable
fun QuizApp(context: Context = LocalContext.current) {
    var perguntas by remember { mutableStateOf<List<Pergunta>>(emptyList()) } // inicia vazio
    var tela by remember { mutableStateOf("inicio") }
    var index by remember { mutableIntStateOf(0) } // primeira pergunta (0, 1, 2, 3, 4)
    var pontos by remember { mutableIntStateOf(0) } // 0 pontos

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (tela) {
            "inicio" -> {
                Text("Quiz de Países", fontSize = 24.sp, modifier = Modifier.padding(20.dp))
                Button(onClick = {
                    perguntas = carregarPerguntas(context).shuffled().take(5) // embaralha aqui
                    index = 0
                    pontos = 0
                    tela = "quiz" // quando clicar no botão muda para tela quiz
                }) {
                    Text("Iniciar")
                }
            }

            "quiz" -> {
                if (index < perguntas.size) { // continua as perguntas até n = 5
                    val p = perguntas[index]
                    val imageId =
                        context.resources.getIdentifier(p.imagem, "drawable", context.packageName)

                    if (imageId != 0) { // tamanho padrão quando tem imagem
                        Image(
                            painter = painterResource(id = imageId),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(8.dp)
                        )
                    }

                    Text(p.texto, fontSize = 20.sp, modifier = Modifier.padding(16.dp))
                    p.opcoes.forEachIndexed { i, opcao -> // cria um botao para cada opção
                        Button(
                            onClick = {
                                if (i == p.respostaCorreta) pontos++
                                index++
                                if (index >= perguntas.size) tela = "resultado" // avança até a ultima pergunta depois muda para tela final
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) { Text(opcao) }
                    }
                }
            }

            "resultado" -> {
                val msg = when {
                    pontos == 5 -> "Geógrafo mestre!"
                    pontos >= 4 -> "Globetrotter!"
                    pontos >= 2 -> "Viajante informado."
                    else -> "Turista iniciante..."
                }
                Text("Você acertou $pontos de ${perguntas.size}", fontSize = 22.sp)
                Text(msg, fontSize = 26.sp, modifier = Modifier.padding(20.dp))
                Button(onClick = { tela = "inicio" }) { // volta para tela inicial
                    Text("Jogar novamente")
                }
            }
        }
    }
}
