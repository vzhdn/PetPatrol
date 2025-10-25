package com.bignerdranch.android.petPatrol

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.core.view.doOnLayout
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bignerdranch.android.petPatrol.databinding.FragmentPetDetailBinding

import kotlinx.coroutines.launch
import java.io.File
import java.util.Date
import androidx.core.net.toUri
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.OnTokenCanceledListener

class PetDetailFragment : Fragment() {

    private var _binding: FragmentPetDetailBinding? = null
    private val binding get() = checkNotNull(_binding){
            "Cannot access binding because it is null. Is view visable?"
        }

    private val args: PetDetailFragmentArgs by navArgs()

    private val petDetailViewModel: PetDetailViewModel by viewModels {
        PetDetailViewModelFactory(args.petId)
    }
    private val takePhoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    )   { didTakePhoto: Boolean ->
        if (didTakePhoto && photoName != null){
            petDetailViewModel.updatePet { oldPet ->
                oldPet.copy(photoFileName = photoName)
            }
        }
    }

    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted){
            Log.d("GPS","Permission Granted")
        } else{
            Log.d("GPS","Permission Denied")
        }
    }

    private var photoName: String? =  null

    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        setHasOptionsMenu(true)
        _binding =
            FragmentPetDetailBinding.inflate(inflater,container, false)
        return binding.root

    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater){
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.fragment_pet_detail, menu)
    }

    @Deprecated("Deprecated in Java")
    override fun onOptionsItemSelected(item: MenuItem): Boolean{
        return when (item.itemId){
            R.id.delete_pet -> {
                showDeleteDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireContext())
        binding.apply {
            // --- Set sighting title --- //
            petTitle.doOnTextChanged { text, _, _, _ ->
                petDetailViewModel.updatePet { oldPet ->
                    oldPet.copy(title = text.toString())
                }
            }
            // --- Set address --- //
            petAddress.doOnTextChanged { text, _, _, _ ->
                petDetailViewModel.updatePet { oldPet ->
                    oldPet.copy(address = text.toString())
                }
            }
            // --- Set breed --- //
            petBreed.doOnTextChanged { text, _, _, _ ->
                petDetailViewModel.updatePet { oldPet ->
                    oldPet.copy(breed = text.toString())
                }
            }

            // --- Set colour --- //
            petColour.doOnTextChanged { text, _, _, _ ->
                petDetailViewModel.updatePet {oldPet ->
                    oldPet.copy(colour = text.toString())
                }
            }

            // --- Set pet species status --- //
            petSpecies.setOnCheckedChangeListener { _, checkedId ->
                val speciesString = when (checkedId) {
                    R.id.pet_species_dog -> 1
                    R.id.pet_species_cat -> 2
                    R.id.pet_species_bird -> 3
                    else -> 0
                }
                petDetailViewModel.updatePet { oldPet ->
                    oldPet.copy(species = speciesString)
                }
            }

            // --- Set sighting status --- //
            petStatus.setOnCheckedChangeListener{_, checkedId ->
                val statusInt = when (checkedId){
                    R.id.pet_sighting_status_found -> 1 // If found selected, int 1
                    R.id.pet_sighting_status_returned -> 2  //... returned, int 2
                    else -> 0   // Set status to seen by otherwise
                }
                petDetailViewModel.updatePet { oldPet ->
                    oldPet.copy(status = statusInt)
                }
            }

            // --- Take photo --- //
            petCamera.setOnClickListener { // When camera button is pressed
                photoName = "IMG_${Date()}.JPG" // Assign image name
                val photoFile = File(requireContext().applicationContext.filesDir, photoName)
                val photoUri = FileProvider.getUriForFile(
                    requireContext(),
                    "com.bignerdranch.android.petPatrol.fileprovider", photoFile
                )
                takePhoto.launch(photoUri) // Launch camera
            }
            val captureImageIntent = takePhoto.contract.createIntent( // Create intent for camera
                requireContext(),
                "".toUri()
            )
            petCamera.isEnabled = canResolveIntent(captureImageIntent) // Enable camera button if intent can be resolved

            // Show photo
            binding.petPhoto.setOnClickListener {
                val currentPet = petDetailViewModel.pet.value
                val photoFileName = currentPet?.photoFileName ?: ""
                val photoFile = File(requireContext().applicationContext.filesDir, photoFileName)
                if (photoFileName.isBlank()) {
                    Log.d("PetPhoto", "No photo available")
                    Toast.makeText(requireContext(), "No photo available", Toast.LENGTH_SHORT)
                        .show()

                } else {
                    PetPhotoFragment.newInstance(photoFile.path)
                        .show(parentFragmentManager, "PetPhotoDialog")
                }
            }

            // Get GPS
            getGps.setOnClickListener {
                if (ActivityCompat.checkSelfPermission(
                        requireContext(),
                        android.Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                        requireContext(),
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    // Permission Granted //
                    Log.d("GPS", "Have permission. Attempting to get location")

                    if (GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(
                            requireContext()
                        ) == ConnectionResult.SUCCESS
                    ) {
                        // Get location
                        fusedLocationProviderClient.getCurrentLocation(
                            Priority.PRIORITY_HIGH_ACCURACY,
                            object : CancellationToken() {
                                override fun onCanceledRequested(p0: OnTokenCanceledListener) =
                                    CancellationTokenSource().token

                                override fun isCancellationRequested() = false
                            }
                        ).addOnSuccessListener { location: Location? ->
                            Log.d("GPS", "Location: $location")
                            location?.let {
                                petDetailViewModel.updatePet { oldPet ->
                                    oldPet.copy(lat = location.latitude, lon = location.longitude)
                                }
                                binding.petSightingLocation.text =
                                    getString(R.string.location_text, location.latitude, location.longitude)
                            }
                        } .addOnFailureListener {exception ->
                            Log.e("GPS", "Error getting location: $exception")
                        }
                    }
                } else {

                Log.d("GPS", "No permission. Requesting permission")
                    requestLocationPermission.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }
            openMap.setOnClickListener{
                val currentPet = petDetailViewModel.pet.value

                if (currentPet != null && (currentPet.lat != 0.0 || currentPet.lon != 0.0)){
                    val lat = currentPet.lat
                    val lon = currentPet.lon
                    val geoUri = Uri.parse("geo:$lat,$lon")
                    val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                    if (canResolveIntent(mapIntent)){
                        startActivity(mapIntent)
                    } else {
                        Log.e("MapIntent","Cannot resolve map intent")
                    }
                } else {
                    Toast.makeText(requireContext(), "No location available", Toast.LENGTH_SHORT).show()
                }
            }
        } // onViewCreated : End Bracket

        viewLifecycleOwner.lifecycleScope.launch{
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED){
                petDetailViewModel.pet.collect{ pet ->
                    pet?.let { updateUi(it) }
                }
            }
        }

        setFragmentResultListener(
            DatePickerFragment.REQUEST_KEY_DATE
        ) { _, bundle ->
            val newDate =
                bundle.getSerializable(DatePickerFragment.BUNDLE_KEY_DATE) as Date
            petDetailViewModel.updatePet {it.copy(date =newDate)}
        }
    }

    override fun onStop(){
        super.onStop()
        petDetailViewModel.savePet()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun updateUi(pet: Pet){
        binding.apply {
            // --- Update title --- //
            if (petTitle.text.toString() != pet.title) {
                petTitle.setText(pet.title)
            }
            // --- Update address --- //
            if (petAddress.text.toString() != pet.address) {
                petAddress.setText(pet.address)
            }

            // --- Update Date --- //
            petSightingDate.text = pet.date.toString()
            petSightingDate.setOnClickListener {
                findNavController().navigate(
                    PetDetailFragmentDirections.selectDate(pet.date)
                )
            }
            // --- Update Breed --- //
            if (petBreed.text.toString() != pet.breed) {
                petBreed.setText(pet.breed)
            }
            // --- Update Colour --- //
            if (petColour.text.toString() != pet.colour) {
                petColour.setText(pet.colour)
            }
            // --- Update status --- //
            val statusIdToCheck = when (pet.status){
                1 -> R.id.pet_sighting_status_found
                2 -> R.id.pet_sighting_status_returned
                else -> R.id.pet_sighting_status_seen
            }
            petStatus.check(statusIdToCheck)

            // --- Update species --- //
            val speciesIdToCheck = when (pet.species){
                1 -> R.id.pet_species_dog
                2 -> R.id.pet_species_cat
                3 -> R.id.pet_species_bird
                else -> R.id.pet_species_other
            }
            petSpecies.check(speciesIdToCheck)

            // --- Generate Report --- //
            petSightingReport.setOnClickListener{
                val reportIntent = Intent(Intent.ACTION_SEND).apply{
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, getPetReport(pet))
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        getString(R.string.pet_sighting_report_subject)
                    )
                }
                val chooserIntent = Intent.createChooser(
                    reportIntent, getString(R.string.send_report)
                )
                startActivity(chooserIntent)
            }

            // --- Update photo --- //
            updatePhoto(pet.photoFileName)
            if (pet.lat != 0.0 && pet.lon != 0.0){
                petSightingLocation.text = getString(R.string.location_text, pet.lat, pet.lon)
            } else{
                petSightingLocation.text = getString(R.string.location_prompt)
            }
        }

    }

    // --- Generate Pet Sighting Report --- //
    private fun getPetReport(pet: Pet): String{

        val titleString = pet.title
        val dateString = DateFormat.format("dd MMM yyyy", pet.date).toString()
        val timeString = DateFormat.format("h:mm a", pet.date).toString()
        val addressString = if (pet.address.isBlank()){
            getString(R.string.pet_sighting_report_unspecified)
        } else {
            pet.address
        }
        val speciesString = when (pet.species) {
            1 -> getString(R.string.species_dog)
            2 -> getString(R.string.species_cat)
            3 -> getString(R.string.species_bird)
            else -> getString(R.string.species_other)
        }
        val statusString= when (pet.status) {
            1 -> getString(R.string.pet_status_found_label)
            2 -> getString(R.string.pet_status_returned_label)
            else -> getString(R.string.pet_status_seen_label)
        }
        val breedString = if (pet.breed.isBlank()) {
            getString(R.string.pet_sighting_report_unspecified)
        } else {
            pet.breed
        }
        val colourString = if (pet.colour.isBlank()) {
            getString(R.string.pet_sighting_report_unspecified)
        } else {
            pet.colour
        }
        val locationString = getString(R.string.location_text,pet.lat,pet.lon)

        return getString(
            R.string.pet_sighting_report,
            statusString, titleString, timeString, addressString ,dateString, speciesString, colourString, breedString, locationString
        )
    }

    private fun canResolveIntent(intent: Intent): Boolean {
        val packageManager: PackageManager = requireActivity().packageManager
        val resolvedActivity: ResolveInfo? =
            packageManager.resolveActivity(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY
            )
        return resolvedActivity != null
    }

    private fun updatePhoto(photoFileName: String?) {
        if (binding.petPhoto.tag != photoFileName){
            val photoFile = photoFileName?.let{
                File(requireContext().applicationContext.filesDir, it)
            }
            if (photoFile?.exists() == true){
                binding.petPhoto.doOnLayout { measuredView ->
                    val scaledBitmap = getScaledBitmap(photoFile.path,measuredView.width,measuredView.height)
                    binding.petPhoto.setImageBitmap(scaledBitmap)
                    binding.petPhoto.tag = photoFileName
                }
            }else {
                binding.petPhoto.setImageBitmap(null)
                binding.petPhoto.tag = null
            }
        }
    }

    private fun deleteCurrentPet(){
        viewLifecycleOwner.lifecycleScope.launch {
            petDetailViewModel.pet.value?.let{ pet ->
                petDetailViewModel.deletePet(pet)
                findNavController().popBackStack()
            }
        }
    }
    private fun showDeleteDialog(){
        AlertDialog.Builder(requireContext())
            .setTitle("Delete sighting?")
            .setMessage("Are you sure you want to delete this sighting?")
            .setPositiveButton("Yes") {_, _ ->
                deleteCurrentPet()
            }.setNegativeButton("No", null).show()
    }
} // Final Bracket