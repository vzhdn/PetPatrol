package com.bignerdranch.android.petPatrol

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import com.bignerdranch.android.petPatrol.databinding.FragmentHelpBinding

class HelpFragment : Fragment() {

    private var _binding: FragmentHelpBinding? = null
    private val binding get() = checkNotNull(_binding) {"_binding is null. Is the view visible?"}

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHelpBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.helpWebView.webViewClient = WebViewClient()
        binding.helpWebView.loadUrl("https://www.rspcaqld.org.au/what-we-do/lost-animals”")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}