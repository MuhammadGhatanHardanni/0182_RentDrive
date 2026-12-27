package com.example.rentdrive

import com.example.rentdrive.data.repository.mapHttpError
import com.example.rentdrive.data.repository.mapNetworkException
import com.example.rentdrive.data.repository.parseApiErrorMessage
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkErrorMappingTest {

    @Test
    fun parseApiErrorMessage_extractsFieldOrTopLevelMessage() {
        val withFieldErrors = """
            {"success":false,"message":"Validasi gagal","errors":{"nomor_polisi":["Nomor polisi tidak valid"]}}
        """.trimIndent()
        assertEquals("Nomor polisi tidak valid", parseApiErrorMessage(withFieldErrors))

        val withTopLevelMessage = """{"success":false,"message":"Jadwal kendaraan bentrok"}"""
        assertEquals("Jadwal kendaraan bentrok", parseApiErrorMessage(withTopLevelMessage))

        assertNull(parseApiErrorMessage(""))
        assertNull(parseApiErrorMessage("not-a-json"))
    }

    @Test
    fun mapHttpError_returnsFriendlyMessagesForCommonCodes() {
        assertTrue(mapHttpError(400).contains("tidak valid", ignoreCase = true))
        assertTrue(mapHttpError(401).contains("sesi", ignoreCase = true))
        assertTrue(mapHttpError(403).contains("hak akses", ignoreCase = true))
        assertTrue(mapHttpError(404).contains("tidak ditemukan", ignoreCase = true))
        assertTrue(mapHttpError(409).contains("bertabrakan", ignoreCase = true))
        assertTrue(mapHttpError(413).contains("2 MB", ignoreCase = true))
        assertTrue(mapHttpError(422).contains("validasi", ignoreCase = true))
        assertTrue(mapHttpError(429).contains("terlalu banyak", ignoreCase = true))
        assertTrue(mapHttpError(503).contains("server", ignoreCase = true))
    }

    @Test
    fun mapNetworkException_returnsSpecificIndonesianGuidance() {
        assertTrue(mapNetworkException(SocketTimeoutException("timeout")).contains("waktu koneksi", ignoreCase = true))
        assertTrue(mapNetworkException(ConnectException("refused")).contains("backend aktif", ignoreCase = true))
        assertTrue(mapNetworkException(UnknownHostException("host")).contains("jaringan tidak tersedia", ignoreCase = true))
        assertTrue(mapNetworkException(SSLHandshakeException("ssl")).contains("SSL", ignoreCase = true))
        assertTrue(mapNetworkException(JsonSyntaxException("bad json")).contains("Format respons", ignoreCase = true))
        assertTrue(mapNetworkException(IOException("io")).contains("gangguan koneksi", ignoreCase = true))
    }
}
