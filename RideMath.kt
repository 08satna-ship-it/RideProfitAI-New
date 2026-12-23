package com.rideprofit.ai
import java.util.Locale
object RideMath {
    data class Analysis(val fare:Double,val km:Double,val fuel:Double,val netPerKm:Double)
    fun analyze(raw:String):Analysis? {
        val s=raw.lowercase(Locale.US).replace(",","")
        val fare=findMoney(s) ?: return null
        val distances=Regex("""\b\d+(?:\.\d+)?\s*km\b""").findAll(s).mapNotNull { Regex("""\d+(?:\.\d+)?""").find(it.value)?.value?.toDoubleOrNull() }.toList()
        if(distances.isEmpty()) return null
        val km=distances.take(2).sum()
        if(km<=0.0 || km>100.0) return null
        val fuel=km*(103.0/60.0)
        val net=(fare-fuel-km)/km
        return Analysis(fare,km,fuel,net)
    }
    private fun findMoney(s:String):Double? {
        val patterns=listOf(Regex("""(?:₹|rs\.?\s*)(\d{1,4}(?:\.\d{1,2})?)"""),Regex("""(\d{1,4}(?:\.\d{1,2})?)\s*(?:rupees|inr)"""))
        return patterns.firstNotNullOfOrNull { p -> p.find(s)?.groupValues?.get(1)?.toDoubleOrNull() }
    }
}
