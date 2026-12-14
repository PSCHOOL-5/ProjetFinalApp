package gg.techinfo.p56

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

enum class Ville(val nom: String, val latitude: Double, val longitude: Double) {
    MONTREAL("Montréal", 45.5017, -73.5673),
    LAVAL("Laval", 45.6066, -73.7124),
    QUEBEC("Québec", 46.8139, -71.2080)
}

data class Meteo(
    val time: String,
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("relative_humidity_2m") val humidite: Int,
    @SerializedName("wind_speed_10m") val vent: Double,
    @SerializedName("weather_code") val code: Int
)

data class ReponseMeteo(val current: Meteo)

// Retrofit + interface GET + dépôt, comme ApiSTM.kt.
interface MeteoApi {
    @GET("forecast?current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&timezone=auto")
    suspend fun getMeteo(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ): ReponseMeteo
}

// L'interface permet de tester le ViewModel sans connexion Internet.
interface SourceMeteo {
    suspend fun getMeteo(ville: Ville): Meteo
}

class DepotMeteo : SourceMeteo {
    private val api = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/v1/")
        .client(OkHttpClient.Builder().build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(MeteoApi::class.java)

    override suspend fun getMeteo(ville: Ville): Meteo {
        return api.getMeteo(ville.latitude, ville.longitude).current
    }
}

fun descriptionMeteo(code: Int): String = when (code) {
    0 -> "Ciel dégagé"
    1, 2 -> "Partiellement nuageux"
    3 -> "Couvert"
    45, 48 -> "Brouillard"
    51, 53, 55 -> "Bruine"
    56, 57, 66, 67 -> "Précipitations verglaçantes"
    61, 63, 65, 80, 81, 82 -> "Pluie"
    71, 73, 75, 77, 85, 86 -> "Neige"
    95, 96, 99 -> "Orage"
    else -> "Conditions inconnues"
}
