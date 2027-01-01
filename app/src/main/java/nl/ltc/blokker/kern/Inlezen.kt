package nl.ltc.blokker.kern

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/** Instellingen naar tekst en terug. */
object Inlezen {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun schrijf(i: Instellingen) = json.encodeToString(Instellingen.serializer(), i)

    /** Eén schakelaar of aanvraag die deze versie niet kent valt weg. De rest blijft staan. Gooit een fout als het bestand stuk is. */
    fun lees(tekst: String): Instellingen {
        val alles = json.parseToJsonElement(tekst).jsonObject.toMutableMap()
        bekende(alles, "aan", Schakel.serializer())
        bekende(alles, "wachtrij", Verzoek.serializer())
        return json.decodeFromJsonElement(Instellingen.serializer(), JsonObject(alles))
    }

    private fun bekende(alles: MutableMap<String, JsonElement>, naam: String, vorm: KSerializer<*>) {
        val rij = alles[naam] ?: return
        alles[naam] = JsonArray(rij.jsonArray.filter { runCatching { json.decodeFromJsonElement(vorm, it) }.isSuccess })
    }
}
