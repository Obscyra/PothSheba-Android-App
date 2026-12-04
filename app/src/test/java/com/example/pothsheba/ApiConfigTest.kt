package com.example.pothsheba

import com.example.pothsheba.core.config.ApiConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiConfigTest {

    @Test
    fun normalizeBaseUrl_handlesBlankAndProduction() {
        assertEquals(ApiConfig.DEFAULT_BASE_URL, ApiConfig.normalizeBaseUrl(""))
        assertEquals(ApiConfig.DEFAULT_BASE_URL, ApiConfig.normalizeBaseUrl("   "))
        assertEquals("https://pothsheba.vercel.app/", ApiConfig.normalizeBaseUrl("pothsheba.vercel.app"))
        assertEquals("https://pothsheba.vercel.app/", ApiConfig.normalizeBaseUrl("https://pothsheba.vercel.app/api"))
    }

    @Test
    fun normalizeBaseUrl_usesHttpForLocalAndLanHostsWithoutScheme() {
        assertEquals("http://localhost:3000/", ApiConfig.normalizeBaseUrl("localhost:3000"))
        assertEquals("http://10.0.2.2:3000/", ApiConfig.normalizeBaseUrl("10.0.2.2:3000"))
        assertEquals("http://127.0.0.1:3000/", ApiConfig.normalizeBaseUrl("127.0.0.1:3000"))
        assertEquals("http://192.168.1.50:3000/", ApiConfig.normalizeBaseUrl("192.168.1.50:3000"))
        assertEquals("http://172.20.10.2:3000/", ApiConfig.normalizeBaseUrl("172.20.10.2:3000"))
    }

    @Test
    fun normalizeBaseUrl_preservesExplicitScheme() {
        assertEquals("http://my-custom.dev:8080/", ApiConfig.normalizeBaseUrl("http://my-custom.dev:8080/"))
        assertEquals("https://192.168.1.50:8443/", ApiConfig.normalizeBaseUrl("https://192.168.1.50:8443"))
    }
}
