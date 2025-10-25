package com.bignerdranch.android.petPatrol

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bignerdranch.android.petPatrol.databinding.FragmentPetListBinding
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID

private const val TAG = "PetListFragment"

class PetListFragment : Fragment() {

    private var _binding: FragmentPetListBinding? = null
    private val binding
        get() = checkNotNull(_binding) {
            "Cannot access binding because it is null. Is the view visible?"
        }
    private val petListViewModel: PetListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPetListBinding.inflate(inflater, container, false)

        binding.petRecyclerView.layoutManager = LinearLayoutManager(context)

        return binding.root
    }

    override fun onDestroyView(){
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                petListViewModel.pets.collect { pets ->
                    binding.petRecyclerView.adapter =
                        PetHolder.PetListAdapter(pets) { petId ->
                            findNavController().navigate(
                                PetListFragmentDirections.showPetDetail(petId)
                            )
                        }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater){
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.fragment_pet_list, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean{
       return when (item.itemId){
           R.id.new_pet -> {
               showNewPet()
               true
           }

           R.id.show_help -> {
               showHelp()
               true
           }

           else -> super.onOptionsItemSelected(item)

       }
    }
    // --- Create new pet entry --- //
    private fun showNewPet(){
        viewLifecycleOwner.lifecycleScope.launch{
            val newPet = Pet(
                id = UUID.randomUUID(),
                title = "",
                address = "",
                date = Date(),
                status = 0
            )
            petListViewModel.addPet(newPet)
            findNavController().navigate(
                PetListFragmentDirections.showPetDetail(newPet.id))
        }
    }
    // --- Show help screen --- //
    private fun showHelp(){
        findNavController().navigate(R.id.helpFragment)
        true
    }

}