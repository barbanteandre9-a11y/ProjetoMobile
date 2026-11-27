package com.example.psiconnect.util

import java.text.SimpleDateFormat
import java.text.ParsePosition
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DataHoraUtils {
    fun instante(data: String, hora: String): Long? {
        val texto = "${data.trim()} ${hora.trim()}"
        if (!Regex("[0-9]{2}/[0-9]{2}/[0-9]{4} [0-9]{2}:[0-9]{2}").matches(texto)) return null
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("America/Sao_Paulo")
        }
        val pos = ParsePosition(0)
        val dataHora = formato.parse(texto, pos)
        return dataHora?.time?.takeIf { pos.index == texto.length }
    }

    fun horarioFuturo(data: String, hora: String, agora: Long = System.currentTimeMillis()): Boolean =
        instante(data, hora)?.let { it > agora } ?: false

    fun formatarDataCalendario(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(millis))
}
