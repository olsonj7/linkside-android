package com.linkside.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.SavedSwingAnalysis
import com.linkside.app.data.model.SwingAnalysisResult
import com.linkside.app.data.repository.LinksideRepository
import com.linkside.app.data.swing.SwingHistoryStore
import com.linkside.app.data.swing.SwingPoseExtractor
import com.linkside.app.data.swing.SwingTooShortException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed class SwingAnalysisState {
    data object Idle : SwingAnalysisState()
    data class Extracting(val progress: Double) : SwingAnalysisState()
    data object Analyzing : SwingAnalysisState()
    data class Done(val result: SwingAnalysisResult) : SwingAnalysisState()
    data class Error(val message: String) : SwingAnalysisState()
}

data class SwingAnalysisUiState(
    val analysisState: SwingAnalysisState = SwingAnalysisState.Idle,
    val thumbnails: List<Bitmap> = emptyList(),
    val savedAnalyses: List<SavedSwingAnalysis> = emptyList(),
    val didSaveCurrent: Boolean = false,
)

class SwingAnalysisViewModel(
    application: Application,
    private val repository: LinksideRepository,
    private val userId: String?,
) : AndroidViewModel(application) {
    private val history = SwingHistoryStore(application)
    private val extractor = SwingPoseExtractor(application)

    private val _uiState = MutableStateFlow(
        SwingAnalysisUiState(savedAnalyses = history.load(userId)),
    )
    val uiState: StateFlow<SwingAnalysisUiState> = _uiState.asStateFlow()

    fun analyze(uri: Uri) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    analysisState = SwingAnalysisState.Extracting(0.0),
                    thumbnails = emptyList(),
                    didSaveCurrent = false,
                )
            }
            try {
                val (frames, thumbs) = extractor.extract(uri) { progress, snapshot ->
                    _uiState.update {
                        it.copy(
                            analysisState = SwingAnalysisState.Extracting(progress),
                            thumbnails = snapshot,
                        )
                    }
                }
                _uiState.update {
                    it.copy(analysisState = SwingAnalysisState.Analyzing, thumbnails = thumbs)
                }
                val result = repository.analyzeSwing(frames)
                _uiState.update { it.copy(analysisState = SwingAnalysisState.Done(result)) }
            } catch (e: SwingTooShortException) {
                _uiState.update { it.copy(analysisState = SwingAnalysisState.Error(e.message ?: "Video is too short.")) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(analysisState = SwingAnalysisState.Error(e.message ?: "Analysis failed."))
                }
            }
        }
    }

    fun saveCurrent() {
        val done = _uiState.value.analysisState as? SwingAnalysisState.Done ?: return
        val thumbs = _uiState.value.thumbnails
        val thumb = thumbs.getOrNull(minOf(5, thumbs.lastIndex)).let { bitmap ->
            bitmap?.let { SwingPoseExtractor.jpegBase64(it, quality = 60) }
        }
        val entry = SavedSwingAnalysis(
            id = UUID.randomUUID().toString(),
            date = System.currentTimeMillis(),
            result = done.result,
            thumbnailBase64 = thumb,
        )
        history.save(entry, userId)
        _uiState.update {
            it.copy(savedAnalyses = history.load(userId), didSaveCurrent = true)
        }
    }

    fun deleteSaved(id: String) {
        history.delete(id, userId)
        _uiState.update { it.copy(savedAnalyses = history.load(userId)) }
    }

    fun reset() {
        _uiState.update {
            it.copy(
                analysisState = SwingAnalysisState.Idle,
                thumbnails = emptyList(),
                didSaveCurrent = false,
            )
        }
    }

    class Factory(
        private val application: Application,
        private val repository: LinksideRepository,
        private val userId: String?,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SwingAnalysisViewModel(application, repository, userId) as T
    }
}
