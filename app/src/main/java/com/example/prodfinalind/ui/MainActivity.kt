package com.example.prodfinalind.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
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

        val apiService: UserTips = retrofit.create(UserTips::class.java)
        lifecycleScope.launch {
            val response = apiService.getData("",
                "Валиев Максим Подзалупин")

            if (response.isSuccessful) {
                val resultString = response.body()?.string()
                println("Успех: $resultString")
            } else {
                println("Ошибка API: ${response.code()} ${response.errorBody()?.string()}")
            }
        }

        setContent {
            val navController = rememberNavController()
            LoanHubApp(navController)
        }
    }
}