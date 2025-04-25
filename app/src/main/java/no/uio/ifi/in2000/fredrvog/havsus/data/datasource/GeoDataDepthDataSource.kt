import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.serialization.gson.gson
import kotlinx.coroutines.runBlocking

class GeoDataDepthDatasource {
    private val baseUrl = "https://ws.geonorge.no/hoydedata/v1/punkt"

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            gson()
        }
        defaultRequest {
            header(
                "User-Agent",
                "HavsUsApp/0.1 https://github.com/FredrikVE/HavSus.git"
            )
        }
    }

    suspend fun fetchDepthData(lat: String, lon: String): DepthData? {
        return try {
            val response: HttpResponse = client.get(baseUrl) {
                url {
                    parameters.append("koordsys", "4326")
                    parameters.append("nord", lat)
                    parameters.append("ost", lon)
                }
            }
            val parsedResponse: GeoDataResponse = response.body()
            parsedResponse.punkter.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun checkConnection(): HttpResponse {
        return client.get(baseUrl)
    }
}



fun main() = runBlocking {
    val datasource = GeoDataDepthDatasource()

    val lat = "59.901317"  //Stranda på sørenga
    val lon = "10.750747"

    println("Sjekker forbindelse til Kartverket...")
    val response = datasource.checkConnection()
    println("Responskode: ${response.status.value}")

    println("Henter dybdedata for $lat, $lon...")
    val depthData = datasource.fetchDepthData(lat, lon)

    if (depthData != null) {
        println("Dybde (meter): ${depthData.z}")
        println("Datakilde: ${depthData.datakilde}")
        println("Terrengtype: ${depthData.terreng}")
    } else {
        println("Noe gikk galt – kunne ikke hente dybdedata.")
    }
}

