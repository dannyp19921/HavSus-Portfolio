package no.uio.ifi.in2000.team32.prosjekt.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.serialization.gson.gson


abstract class DataSource {
    protected val hostURL: String = "https://api.met.no/"
    protected val client = HttpClient(Android) {
        install(ContentNegotiation) {
            gson()
        }

        defaultRequest {
            // Her kan du eventuelt sette en base-URL, men husk at noen kall kan trenge fullstendig URL
            header("User-Agent", "HavsUsApp/0.1 https://github.com/FredrikVE/HavSus.git")
        } // Appen burde kunne kjøre selv om 'BuildConfig' skulle være "rød"
    }

    abstract suspend fun checkConnection(): HttpResponse
}
