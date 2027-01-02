package nl.ltc.blokker

import android.app.Application
import nl.ltc.blokker.data.Lijsten
import nl.ltc.blokker.data.LijstTaak
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.data.WoordenLader
import nl.ltc.blokker.dienst.WaakTaak

class BlokkerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Opslag.start(this)
        Lijsten.start(this)
        WoordenLader.start(this)
        LijstTaak.plan(this)
        WaakTaak.plan(this)
    }
}
