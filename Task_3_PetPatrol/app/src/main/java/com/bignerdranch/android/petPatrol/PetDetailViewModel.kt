package com.bignerdranch.android.petPatrol

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class PetDetailViewModel(petId: UUID): ViewModel() {
    private val petRepository = PetRepository.get()
    private val _pet: MutableStateFlow<Pet?> = MutableStateFlow(null)
    val pet: StateFlow<Pet?> = _pet.asStateFlow()

    init {
        viewModelScope.launch {
            _pet.value = petRepository.getPet(petId)
        }
    }
    // --- update pet information --- //
    fun updatePet(onUpdate: (Pet) -> Pet) {
        _pet.update { oldPet ->
            oldPet?.let { onUpdate(it) }
        }
    }
    // --- save pet information to DB --- //
    fun savePet() {
        pet.value?.let { currentPet ->
            viewModelScope.launch {
                petRepository.updatePet(currentPet)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
            pet.value?.let { petRepository.updatePet(it) }
        }

    fun deletePet(pet: Pet) {
        viewModelScope.launch {
            petRepository.deletePet(pet)
        }
    }



}




class PetDetailViewModelFactory(
    private val petId: UUID
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PetDetailViewModel(petId) as T
    }
}