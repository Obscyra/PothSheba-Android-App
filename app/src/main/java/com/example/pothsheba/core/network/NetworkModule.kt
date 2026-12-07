package com.example.pothsheba.core.network

import com.example.pothsheba.BuildConfig
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.storage.SessionManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.Cache
import okhttp3.CacheControl
import okhttp3.ConnectionPool
import okhttp3.ConnectionSpec
import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit

object NetworkModule {

    val gson: Gson = GsonBuilder()
        .setLenient()
        .create()

    private val ipv4FirstDns = Dns { hostname ->
        val addresses = Dns.SYSTEM.lookup(hostname)
        val ipv4 = ArrayList<InetAddress>(addresses.size)
        val other = ArrayList<InetAddress>(addresses.size)
        for (addr in addresses) {
            if (addr is Inet4Address) ipv4.add(addr) else other.add(addr)
        }
        ipv4 + other
    }

    private val sharedConnectionPool = ConnectionPool(5, 3, TimeUnit.MINUTES)

    fun createOkHttpClient(
        sessionManager: SessionManager,
        cacheDir: File? = null,
        isNetworkAvailable: () -> Boolean = { true }
    ): OkHttpClient {
        val baseUrlInterceptor = Interceptor { chain ->
            val original = chain.request()
            val targetBase = ApiConfig.currentBaseUrl.toHttpUrlOrNull()
            val updatedRequest = if (targetBase != null) {
                val basePathPrefix = targetBase.encodedPath.trimEnd('/')
                val originalPath = original.url.encodedPath
                val finalPath = if (basePathPrefix.isNotEmpty() && !originalPath.startsWith(basePathPrefix)) {
                    "$basePathPrefix$originalPath"
                } else {
                    originalPath
                }
                val newUrl = original.url.newBuilder()
                    .scheme(targetBase.scheme)
                    .host(targetBase.host)
                    .port(targetBase.port)
                    .encodedPath(finalPath)
                    .build()
                original.newBuilder().url(newUrl).build()
            } else {
                original
            }
            chain.proceed(updatedRequest)
        }

        val authInterceptor = Interceptor { chain ->
            val request = chain.request()
            val path = request.url.encodedPath
            val isAuthPublicRoute = path.endsWith("/api/auth/login") ||
                path.endsWith("/api/auth/register")
            val token = sessionManager.currentToken

            val newRequest = if (!isAuthPublicRoute && !token.isNullOrBlank()) {
                request.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .header("Accept", "application/json")
                    .build()
            } else {
                request.newBuilder()
                    .header("Accept", "application/json")
                    .build()
            }
            chain.proceed(newRequest)
        }

        // Serve cached GET responses when offline
        val offlineCacheInterceptor = Interceptor { chain ->
            var request = chain.request()
            if (request.method.equals("GET", ignoreCase = true) && !isNetworkAvailable()) {
                val staleOnlyCache = CacheControl.Builder()
                    .onlyIfCached()
                    .maxStale(1, TimeUnit.DAYS)
                    .build()
                request = request.newBuilder()
                    .cacheControl(staleOnlyCache)
                    .build()
            }
            chain.proceed(request)
        }

        // Retry idempotent GET/HEAD/OPTIONS calls on transient network drops or Vercel/DB cold starts
        val transientRetryInterceptor = Interceptor { chain ->
            val request = chain.request()
            val isIdempotent = request.method.equals("GET", ignoreCase = true) ||
                request.method.equals("HEAD", ignoreCase = true) ||
                request.method.equals("OPTIONS", ignoreCase = true)

            if (!isIdempotent) {
                return@Interceptor chain.proceed(request)
            }

            val maxRetries = 2
            var attempt = 0
            var lastException: IOException? = null

            while (attempt <= maxRetries) {
                try {
                    val response: Response = chain.proceed(request)
                    val isTransientHttp = (
                        response.code == 502 ||
                            response.code == 503 ||
                            response.code == 504 ||
                            (response.code == 500 && request.method.equals("GET", ignoreCase = true))
                        )

                    if (!isTransientHttp || attempt == maxRetries) {
                        return@Interceptor response
                    }
                    response.close()
                } catch (e: IOException) {
                    lastException = e
                    if (chain.call().isCanceled() || attempt == maxRetries) {
                        throw e
                    }
                }

                attempt++
                if (chain.call().isCanceled()) {
                    throw lastException ?: IOException("Request canceled.")
                }
                try {
                    Thread.sleep(350L * attempt)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                }
            }

            throw lastException ?: IOException("Request failed after retries.")
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val builder = OkHttpClient.Builder()
            .dns(ipv4FirstDns)
            .connectionPool(sharedConnectionPool)
            .retryOnConnectionFailure(true)
            .connectionSpecs(
                listOf(
                    ConnectionSpec.MODERN_TLS,
                    ConnectionSpec.COMPATIBLE_TLS,
                    ConnectionSpec.CLEARTEXT
                )
            )
            .connectTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .addInterceptor(baseUrlInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(offlineCacheInterceptor)
            .addInterceptor(transientRetryInterceptor)
            .addInterceptor(loggingInterceptor)

        if (cacheDir != null) {
            builder.cache(Cache(File(cacheDir, "http_api_cache"), 10L * 1024L * 1024L))
        }

        return builder.build()
    }

    /**
     * Dedicated OkHttpClient for Coil image loading.
     * Crucially does NOT rewrite external URLs (Unsplash, Vercel Blob, CDN hosts)
     * to the API server base URL, and only sends the Bearer token when fetching
     * media directly from the configured PothSheba server.
     */
    fun createImageOkHttpClient(sessionManager: SessionManager): OkHttpClient {
        val conditionalAuthInterceptor = Interceptor { chain ->
            val request = chain.request()
            val targetHost = ApiConfig.currentBaseUrl.toHttpUrlOrNull()?.host
            val token = sessionManager.currentToken
            val isSameServer = targetHost != null && request.url.host.equals(targetHost, ignoreCase = true)

            val updated = if (isSameServer && !token.isNullOrBlank()) {
                request.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                request
            }
            chain.proceed(updated)
        }

        return OkHttpClient.Builder()
            .dns(ipv4FirstDns)
            .connectionPool(sharedConnectionPool)
            .retryOnConnectionFailure(true)
            .connectionSpecs(
                listOf(
                    ConnectionSpec.MODERN_TLS,
                    ConnectionSpec.COMPATIBLE_TLS,
                    ConnectionSpec.CLEARTEXT
                )
            )
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(conditionalAuthInterceptor)
            .build()
    }

    fun createApi(okHttpClient: OkHttpClient): PothShebaApi {
        return Retrofit.Builder()
            .baseUrl(ApiConfig.DEFAULT_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(PothShebaApi::class.java)
    }
}
