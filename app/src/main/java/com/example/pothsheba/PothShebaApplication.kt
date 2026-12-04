package com.example.pothsheba

import android.app.Application
import android.util.Base64
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.DataSource
import coil.disk.DiskCache
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.fetch.SourceResult
import coil.memory.MemoryCache
import coil.request.Options
import com.example.pothsheba.core.map.MapPreloadManager
import com.example.pothsheba.core.network.NetworkModule
import com.example.pothsheba.core.network.PothShebaApi
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.repository.AreaAlertRepository
import com.example.pothsheba.data.repository.AuthRepository
import com.example.pothsheba.data.repository.ReportRepository
import com.example.pothsheba.ui.components.configureOsmdroid
import okio.Buffer

class AppContainer(application: Application) {
    val sessionManager = SessionManager(application, NetworkModule.gson)
    val okHttpClient = NetworkModule.createOkHttpClient(sessionManager)
    val imageOkHttpClient = NetworkModule.createImageOkHttpClient(sessionManager)
    val api: PothShebaApi = NetworkModule.createApi(okHttpClient)
    val authRepository = AuthRepository(
        api = api,
        sessionManager = sessionManager,
        onResetNetworkPool = {
            okHttpClient.connectionPool.evictAll()
            imageOkHttpClient.connectionPool.evictAll()
        }
    )
    val reportRepository = ReportRepository(api, sessionManager)
    val areaAlertRepository = AreaAlertRepository(api)
    val mapPreloadManager = MapPreloadManager(application, sessionManager)
}

class PothShebaApplication : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        configureOsmdroid(this)
        container = AppContainer(this)
        container.mapPreloadManager.preloadIfEnabled()
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(container.imageOkHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_image_cache"))
                    .maxSizeBytes(50L * 1024L * 1024L)
                    .build()
            }
            .components {
                add(Base64DataUriFetcher.Factory(applicationContext))
            }
            .crossfade(150)
            .build()
    }
}

/**
 * Custom Coil Fetcher so AsyncImage seamlessly renders both HTTPS URLs
 * and Base64 `data:image/...;base64,...` strings returned by PothSheba backend.
 */
private class Base64DataUriFetcher(
    private val context: android.content.Context,
    private val dataUri: String,
) : Fetcher {

    override suspend fun fetch(): FetchResult {
        val commaIndex = dataUri.indexOf(',')
        require(commaIndex != -1) { "Malformed data URI" }
        val header = dataUri.substring(0, commaIndex)
        val mimeType = header
            .removePrefix("data:")
            .substringBefore(';')
            .ifBlank { "image/jpeg" }
        val base64Payload = dataUri.substring(commaIndex + 1).trim()
        val bytes = Base64.decode(base64Payload, Base64.DEFAULT)
        val buffer = Buffer().write(bytes)
        return SourceResult(
            source = coil.decode.ImageSource(buffer, context),
            mimeType = mimeType,
            dataSource = DataSource.MEMORY
        )
    }

    class Factory(private val context: android.content.Context) : Fetcher.Factory<String> {
        override fun create(data: String, options: Options, imageLoader: ImageLoader): Fetcher? {
            return if (data.startsWith("data:image/", ignoreCase = true)) {
                Base64DataUriFetcher(context, data)
            } else {
                null
            }
        }
    }
}
