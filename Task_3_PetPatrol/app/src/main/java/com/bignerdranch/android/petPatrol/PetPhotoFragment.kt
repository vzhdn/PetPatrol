package com.bignerdranch.android.petPatrol

import android.graphics.Point
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.bignerdranch.android.petPatrol.databinding.FragmentPetPhotoBinding
import java.io.File

class PetPhotoFragment : DialogFragment() {

    private var _binding: FragmentPetPhotoBinding? = null
    private val binding
        get() = checkNotNull(_binding) {
            "Cannot access binding because it is null. Is the view visible?"
        }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPetPhotoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val path = requireArguments().getString(ARG_PHOTO_PATH) ?: return
        val photoFile = File(path)

        if (photoFile.exists()) {

            // Get the size of the screen to safely scale the bitmap
            val window = requireActivity().window
            @Suppress("DEPRECATION") // This is fine for this purpose
            val size = Point()
            @Suppress("DEPRECATION")
            window.windowManager.defaultDisplay.getSize(size)

            // Load the bitmap scaled to the screen size
            val bitmap = getScaledBitmap(
                photoFile.path,
                size.x, // The screen width
                size.y  // The screen height
            )
            binding.petPhoto.setImageBitmap(bitmap)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PHOTO_PATH = "photo_path"

        fun newInstance(photoPath: String): PetPhotoFragment {
            val args = Bundle().apply {
                putString(ARG_PHOTO_PATH, photoPath)
            }
            return PetPhotoFragment().apply {
                arguments = args
            }
        }
    }
}