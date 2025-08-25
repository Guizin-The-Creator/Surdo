package com.example.surdo

// Imports necessários para permissões, reconhecimento de fala e interface
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.Intent
import java.util.*

class MainActivity : AppCompatActivity() {

    // Elementos da tela (botão e texto)
    private lateinit var btnGravar: Button
    private lateinit var tvResultado: TextView

    // Objeto que faz o reconhecimento de voz
    private lateinit var speechRecognizer: SpeechRecognizer

    // Código de requisição para a permissão do microfone
    private val RECORD_AUDIO_REQUEST = 200

    // Método chamado quando a Activity é criada
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Define o layout da tela
        setContentView(R.layout.activity_main)

        // Liga as variáveis Kotlin com os elementos do XML
        btnGravar = findViewById(R.id.btnGravar)
        tvResultado = findViewById(R.id.tvResultado)

        // Verifica se já temos permissão para usar o microfone
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            // Se não tiver, pede a permissão ao usuário
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                RECORD_AUDIO_REQUEST
            )
        }

        // Cria o reconhecedor de fala
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        // Define ação para o botão: quando clicado, começa a escutar
        btnGravar.setOnClickListener {
            startListening()
        }
    }

    // Função que inicia o reconhecimento de voz
    private fun startListening() {
        // Intent especial para reconhecimento de voz
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            // Modelo de linguagem: frases livres
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            // Idioma: mesmo idioma configurado no celular
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }

        // Configura o listener que reage a eventos do reconhecimento de fala
        speechRecognizer.setRecognitionListener(object : RecognitionListener {

            // Quando o microfone está pronto
            override fun onReadyForSpeech(params: Bundle?) {
                tvResultado.text = "🎤 Ouvindo..."
            }

            // Quando o usuário começa a falar
            override fun onBeginningOfSpeech() {}

            // Quando o volume da fala muda (não usado aqui)
            override fun onRmsChanged(rmsdB: Float) {}

            // Quando dados de áudio bruto são recebidos (não usado)
            override fun onBufferReceived(buffer: ByteArray?) {}

            // Quando o usuário para de falar
            override fun onEndOfSpeech() {
                tvResultado.text = "⏳ Processando..."
            }

            // Quando acontece algum erro (sem internet, ruído, etc.)
            override fun onError(error: Int) {
                tvResultado.text = "Erro no reconhecimento. Tente novamente."
            }

            // Quando o resultado final é gerado
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                // Mostra o texto reconhecido ou mensagem se nada foi reconhecido
                tvResultado.text = matches?.joinToString("\n") ?: "Nada reconhecido."
            }

            // Resultados parciais (não usado aqui)
            override fun onPartialResults(partialResults: Bundle?) {}

            // Outros eventos do sistema (não usados)
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        // Inicia o reconhecimento de fala
        speechRecognizer.startListening(intent)
    }

    // Método chamado quando a Activity é destruída (fechada)
    override fun onDestroy() {
        super.onDestroy()
        // Libera recursos do reconhecimento de voz
        speechRecognizer.destroy()
    }
}
