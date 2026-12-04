package com.example.pothsheba.core.map

import android.content.Context
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.ui.components.clearSavedMapData
import com.example.pothsheba.ui.components.configureOsmdroid
import com.example.pothsheba.ui.components.getSavedMapStorageBytes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.tileprovider.cachemanager.CacheManager
import org.osmdroid.tileprovider.modules.SqlTileWriter
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox

data class MapPreloadState(
    val isPreloading: Boolean = false,
    val completedTiles: Int = 0,
    val totalTiles: Int = 0,
    val isSavedReady: Boolean = false,
    val savedBytes: Long = 0L,
    val errorMessage: String? = null
)

class MapPreloadManager(
    private val context: Context,
    private val sessionManager: SessionManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var preloadJob: Job? = null

    private val _state = MutableStateFlow(
        MapPreloadState(savedBytes = getSavedMapStorageBytes(context))
    )
    val state: StateFlow<MapPreloadState> = _state.asStateFlow()

    fun preloadIfEnabled() {
        scope.launch {
            if (sessionManager.isMapPreloadEnabled()) {
                preloadDhakaInternal()
            } else {
                refreshStorageSize()
            }
        }
    }

    fun preloadDhakaNow() {
        if (preloadJob?.isActive == true) return
        preloadJob = scope.launch {
            preloadDhakaInternal()
        }
    }

    fun refreshStorageSize() {
        scope.launch {
            val bytes = getSavedMapStorageBytes(context)
            _state.update { it.copy(savedBytes = bytes) }
        }
    }

    suspend fun clearSavedTiles() = withContext(Dispatchers.IO) {
        preloadJob?.cancel()
        clearSavedMapData(context)
        val bytes = getSavedMapStorageBytes(context)
        _state.update {
            MapPreloadState(
                isPreloading = false,
                completedTiles = 0,
                totalTiles = 0,
                isSavedReady = false,
                savedBytes = bytes
            )
        }
    }

    private suspend fun preloadDhakaInternal() {
        configureOsmdroid(context)
        val tileSource = TileSourceFactory.MAPNIK
        val dhakaMetro = BoundingBox(23.895, 90.475, 23.700, 90.330)
        val centralDhaka = BoundingBox(23.835, 90.435, 23.725, 90.355)

        val tileIndices = LinkedHashSet<Long>().apply {
            addAll(CacheManager.getTilesCoverage(dhakaMetro, 11, 13))
            addAll(CacheManager.getTilesCoverage(centralDhaka, 14, 15))
        }.toList()

        if (tileIndices.isEmpty()) return

        var writer: SqlTileWriter? = null
        try {
            writer = SqlTileWriter()
            val cacheManager = CacheManager(tileSource, writer, 11, 15)

            // Only download tiles not already persisted on disk so existing map data is reused.
            val missingTiles = tileIndices.filter { index ->
                !cacheManager.checkTile(index)
            }

            if (missingTiles.isEmpty()) {
                val bytes = getSavedMapStorageBytes(context)
                _state.update {
                    it.copy(
                        isPreloading = false,
                        completedTiles = tileIndices.size,
                        totalTiles = tileIndices.size,
                        isSavedReady = true,
                        savedBytes = bytes,
                        errorMessage = null
                    )
                }
                return
            }

            _state.update {
                it.copy(
                    isPreloading = true,
                    completedTiles = 0,
                    totalTiles = missingTiles.size,
                    errorMessage = null
                )
            }

            var completed = 0
            for (tileIndex in missingTiles) {
                if (!kotlinx.coroutines.currentCoroutineContext()[Job]!!.isActive) break
                runCatching {
                    cacheManager.loadTile(tileSource, tileIndex)
                }
                completed++
                if (completed % 5 == 0 || completed == missingTiles.size) {
                    _state.update {
                        it.copy(
                            completedTiles = completed,
                            totalTiles = missingTiles.size
                        )
                    }
                }
                delay(20L)
            }

            val bytes = getSavedMapStorageBytes(context)
            _state.update {
                it.copy(
                    isPreloading = false,
                    completedTiles = missingTiles.size,
                    totalTiles = missingTiles.size,
                    isSavedReady = true,
                    savedBytes = bytes,
                    errorMessage = null
                )
            }
        } catch (t: Throwable) {
            val bytes = getSavedMapStorageBytes(context)
            _state.update {
                it.copy(
                    isPreloading = false,
                    savedBytes = bytes,
                    errorMessage = t.message
                )
            }
        } finally {
            runCatching { writer?.onDetach() }
        }
    }
}
