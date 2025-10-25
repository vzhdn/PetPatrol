package com.bignerdranch.android.petPatrol
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
class PetListViewModel : ViewModel() {
    private val petRepository = PetRepository.get()
    private val _pets: MutableStateFlow<List<Pet>> = MutableStateFlow(emptyList())
    val pets: StateFlow<List<Pet>>
        get() = _pets.asStateFlow()

    init { // Initialise
        viewModelScope.launch {
            petRepository.getPets().collect {
                _pets.value = it
            }
        }
    }

    suspend fun addPet(pet: Pet){
        petRepository.addPet(pet)
    }


}




