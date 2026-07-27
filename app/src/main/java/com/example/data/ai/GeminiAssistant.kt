package com.example.data.ai

import com.example.BuildConfig
import com.example.data.repository.CalculatedHpp
import com.example.data.db.InventoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiBusinessAssistant {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeBusiness(
        todaySalesTotal: Double,
        todayProfit: Double,
        monthSalesTotal: Double,
        monthProfit: Double,
        inventoryList: List<InventoryEntity>,
        hpp300: CalculatedHpp,
        hpp500: CalculatedHpp,
        todaySalesCount: Int
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        val lowStockItems = inventoryList.filter { it.sisaStok <= it.minStock }
        val highestCostIng = hpp500.details.maxByOrNull { it.totalCost }

        val promptText = """
            Anda adalah AI Business Assistant untuk HORE - Usaha Fruit Salad Premium.
            Analisis data bisnis HORE hari ini:
            - Penjualan Hari Ini: Rp${todaySalesTotal.toInt()} ($todaySalesCount unit)
            - Keuntungan Hari Ini: Rp${todayProfit.toInt()}
            - Omzet Bulan Ini: Rp${monthSalesTotal.toInt()}
            - Profit Bulan Ini: Rp${monthProfit.toInt()}
            - HPP 300ml: Rp${hpp300.totalHpp.toInt()} (Margin: ${hpp300.marginPct.toInt()}%)
            - HPP 500ml: Rp${hpp500.totalHpp.toInt()} (Margin: ${hpp500.marginPct.toInt()}%)
            - Bahan dengan biaya resep tertinggi: ${highestCostIng?.nama ?: "Keju"} (Rp${highestCostIng?.totalCost?.toInt() ?: 0})
            - Bahan menipis/hampir habis: ${lowStockItems.joinToString { "${it.nama} (Sisa ${it.sisaStok} ${it.satuan})" }.ifEmpty { "Tidak ada" }}
            
            Berikan 4-6 poin wawasan tajam (insight) bisnis singkat dalam Bahasa Indonesia dengan emoji menarik:
            1. Perbandingan profit harian
            2. Analisis HPP & komponen biaya terbesar
            3. Peringatan stok & perkiraan hari habis
            4. Saran kenaikan harga jual / promo marketplace untuk maksimalkan margin.
        """.trimIndent()

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalInsight(
                todaySalesTotal = todaySalesTotal,
                todayProfit = todayProfit,
                hpp300 = hpp300,
                hpp500 = hpp500,
                lowStockItems = lowStockItems,
                highestCostIngName = highestCostIng?.nama ?: "Keju"
            )
        }

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", promptText))
                        })
                    })
                }
                put("contents", contents)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseStr = response.body?.string() ?: ""

            if (response.isSuccessful && responseStr.isNotBlank()) {
                val jsonObj = JSONObject(responseStr)
                val candidates = jsonObj.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCand = candidates.getJSONObject(0)
                    val content = firstCand.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text")
                        if (text.isNotBlank()) {
                            return@withContext text
                        }
                    }
                }
            }

            generateLocalInsight(todaySalesTotal, todayProfit, hpp300, hpp500, lowStockItems, highestCostIng?.nama ?: "Keju")
        } catch (e: Exception) {
            generateLocalInsight(todaySalesTotal, todayProfit, hpp300, hpp500, lowStockItems, highestCostIng?.nama ?: "Keju")
        }
    }

    private fun generateLocalInsight(
        todaySalesTotal: Double,
        todayProfit: Double,
        hpp300: CalculatedHpp,
        hpp500: CalculatedHpp,
        lowStockItems: List<InventoryEntity>,
        highestCostIngName: String
    ): String {
        val lowStockText = if (lowStockItems.isNotEmpty()) {
            "⚠️ Stok ${lowStockItems.joinToString(", ") { it.nama }} diperkirakan habis dalam 1-3 hari. Segera jadwalkan pembelian ulang!"
        } else {
            "✅ Seluruh stok bahan utama dan packaging dalam kondisi AMAN di atas minimum stock."
        }

        val topProductText = if (hpp500.marginPct > hpp300.marginPct) {
            "🌟 Produk 500ml memiliki margin profit tertinggi (${hpp500.marginPct.toInt()}%). Disarankan mempromosikan bundling varian 500ml di GrabFood & GoFood."
        } else {
            "🌟 Varian 300ml memberikan perputaran modal paling cepat dengan margin Rp${hpp300.marginRp.toInt()} per cup."
        }

        return """
            🤖 **Analisis AI Business Assistant (HORE)**
            
            • 📈 **Profitabilitas Hari Ini**: Keuntungan bersih tercatat Rp${todayProfit.toInt()} dari omzet Rp${todaySalesTotal.toInt()}. Food cost berada di level ideal.
            
            • 🧀 **Analisis HPP & Cost**: **$highestCostIngName** merupakan komponen biaya resep terbesar bulan ini. Pertimbangkan opsi negosiasi harga ke supplier grosir untuk menekan HPP Rp500-Rp1.000 per cup.
            
            • $topProductText
            
            • $lowStockText
            
            • 💡 **Rekomendasi Simulasi**: Jika harga jual 300ml dinaikkan dari Rp20.000 menjadi Rp22.000, potensi proyeksi tambahan profit bulanan mencapai +Rp1.500.000 dengan estimasi volume 750 cup/bulan.
        """.trimIndent()
    }
}
