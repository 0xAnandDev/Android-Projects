package com.example.sign_board_translator

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TranslateApi {

    // Calls MyMemory and returns responseData.translatedText.
    // Must be called from a background thread (Dispatchers.IO).
    fun translate(text: String, from: String, to: String): String {
        val q = URLEncoder.encode(text, "UTF-8")
        val pair = URLEncoder.encode("$from|$to", "UTF-8")
        val url = URL("https://api.mymemory.translated.net/get?q=$q&langpair=$pair")

        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        val response = connection.inputStream.bufferedReader().readText()
        connection.disconnect()

        val json = JSONObject(response)
        return json.getJSONObject("responseData").getString("translatedText")
    }
}
