package com.example.reviewresilience

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReviewViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val reviewDataStore: ReviewDataStore
) : ViewModel() {

    // 1. Puntaje (Rating): Sobrevive a rotación (usamos SavedState para máxima seguridad)
    val rating: StateFlow<Float> = savedStateHandle.getStateFlow("rating", 1f)

    // 2. Sobrevive a rotación y muerte de proceso
    val comment: StateFlow<String> = savedStateHandle.getStateFlow("comment", "")

    init {
        viewModelScope.launch {
            val draft = reviewDataStore.draftFlow.first()
            val draftRating = reviewDataStore.draftRatingFlow.first()
            
            // Si el comentario actual está vacío (por ejemplo, primer inicio),
            // cargamos el borrador. Si la app se restauró desde SavedState, 
            // el comentario podría ya tener valor, así que no lo sobrescribimos con el borrador 
            // a menos que esté vacío.
            if (savedStateHandle.get<String>("comment").isNullOrEmpty()) {
                savedStateHandle["comment"] = draft
                // Si estamos restaurando el texto de disco porque se cerró la app, 
                // restauramos también el rating de disco.
                savedStateHandle["rating"] = draftRating
            }
        }
    }

    fun setRating(newRating: Float) {
        savedStateHandle["rating"] = newRating
    }

    fun setComment(newComment: String) {
        savedStateHandle["comment"] = newComment
    }

    fun saveDraft() {
        viewModelScope.launch {
            reviewDataStore.saveDraft(comment.value, rating.value)
        }
    }

    companion object {
        fun provideFactory(reviewDataStore: ReviewDataStore): ViewModelProvider.Factory = 
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                    val savedStateHandle = extras.createSavedStateHandle()
                    return ReviewViewModel(savedStateHandle, reviewDataStore) as T
                }
            }
    }
}
