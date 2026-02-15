package com.example.prodfinalind.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.prodfinalind.BuildConfig
import com.example.prodfinalind.data.SuggestRequest
import com.example.prodfinalind.data.UserTips
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://suggestions.dadata.ru/suggestions/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(UserTips::class.java)

        val queryText = "Викт"

        lifecycleScope.launch {
            try {
                val fullToken = "Token ${BuildConfig.DADATA_API_KEY}"

                val response = apiService.getData(token = fullToken,
                    body = SuggestRequest(query = queryText))

                if (response.isSuccessful) {
                    val result = response.body()?.string()
                    println(result)
                } else {
                    println("Ошибка: ${response.code()} ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                println("Ошибка сети: ${e.message}")
            }
        }

        setContent {
            val navController = rememberNavController()
            LoanHubApp(navController)
        }
    }
}