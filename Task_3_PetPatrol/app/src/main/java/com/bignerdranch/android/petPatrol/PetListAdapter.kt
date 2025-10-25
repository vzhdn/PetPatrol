package com.bignerdranch.android.petPatrol

import android.view.*
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.petPatrol.databinding.ListItemPetBinding
import java.util.UUID

class PetHolder( // ViewHolder
    val binding: ListItemPetBinding
) : RecyclerView.ViewHolder(binding.root){
    fun bind(pet: Pet, onPetClicked: (petId: UUID) -> Unit) {
        val address = if (pet.address.isEmpty()) {
            " "
        } else "Address: ${pet.address}"
        binding.petTitle.text = pet.title
        binding.petSightingDate.text = pet.date.toString()
        binding.petAddress.text = address

        binding.root.setOnClickListener { // When user presses pet
          onPetClicked(pet.id)
        }



}

class PetListAdapter(
    private val pets: List<Pet>,
    private val onPetClicked: (petId: UUID) -> Unit)
    : RecyclerView.Adapter<PetHolder>(){

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ) : PetHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemPetBinding.inflate(inflater, parent, false)
        return PetHolder(binding)
    }

    override fun onBindViewHolder(holder: PetHolder, position: Int) {
        val pet = pets[position]
        holder.bind(pet, onPetClicked)
    }

    override fun getItemCount() = pets.size

    }
}