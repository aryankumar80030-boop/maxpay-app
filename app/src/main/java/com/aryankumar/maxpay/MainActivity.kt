package com.aryankumar.maxpay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private val botToken = "9116218139:AAG2qBatpQqBfYPPLop3JHW-mgZp24YKG-Y"
    private val chatId = "9116218139"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val heading = TextView(this).apply {
            text = "Maxpay Telegram Bridge"
            textSize = 22f
        }

        val messageInput = EditText(this).apply {
            hint = "मैसेज या नोट लिखें..."
        }

        val sendButton = Button(this).apply {
            text = "Telegram पर भेजें"
        }

        val statusView = TextView(this).apply {
            text = "स्टेटस: तैयार"
            textSize = 16f
        }

        rootLayout.addView(heading)
        rootLayout.addView(messageInput)
        rootLayout.addView(sendButton)
        rootLayout.addView(statusView)
        setContentView(rootLayout)

        sendTelegramMessage("Maxpay ऐप शुरू हो गया है।") { ok, detail ->
            runOnUiThread {
                statusView.text = if (ok) "स्टेटस: कनेक्टेड ($detail)" else "स्टेटस: $detail"
            }
        }

        sendButton.setOnClickListener {
            val text = messageInput.text.toString().trim()
            if (text.isEmpty()) {
                statusView.text = "स्टेटस: पहले मैसेज लिखें"
                return@setOnClickListener
            }

            statusView.text = "स्टेटस: भेजा जा रहा है..."
            sendTelegramMessage("Maxpay:\n$text") { ok, detail ->
                runOnUiThread {
                    statusView.text = if (ok) "स्टेटस: भेज दिया गया" else "स्टेटस: विफल ($detail)"
                    if (ok) messageInput.text.clear()
                }
            }
        }
    }

    private fun sendTelegramMessage(message: String, callback: (Boolean, String) -> Unit) {
        if (botToken.isBlank() || botToken == "YOUR_BOT_TOKEN" || chatId.isBlank() || chatId == "YOUR_CHAT_ID") {
            callback(false, "Bot Token या Chat ID डालें")
            return
        }

        thread {
            var connection: HttpURLConnection? = null
            try {
                val encoded = URLEncoder.encode(message, "UTF-8")
                val endpoint = "https://api.telegram.org/bot$botToken/sendMessage?chat_id=$chatId&text=$encoded"
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                val code = connection.responseCode
                if (code in 200..299) {
                    callback(true, "HTTP $code")
                } else {
                    val err = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $code"
                    callback(false, err.take(80))
                }
            } catch (e: Exception) {
                callback(false, e.message ?: "नेटवर्क त्रुटि")
            } finally {
                connection?.disconnect()
            }
        }
    }
}
