package com.example.flo.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.fragment.app.Fragment
import com.example.flo.databinding.FragmentBannnerBinding

class BannerFragment : Fragment() {

    private var imgRes: Int = 0

    private var _binding: FragmentBannnerBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Read argument that was set via newInstance()
        imgRes = arguments?.getInt(ARG_IMG_RES) ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBannnerBinding.inflate(inflater, container, false)
        if (imgRes != 0) binding.bannerImageIv.setImageResource(imgRes)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_IMG_RES = "arg_img_res"

        fun newInstance(@DrawableRes imgRes: Int): BannerFragment = BannerFragment().apply {
            arguments = Bundle().apply { putInt(ARG_IMG_RES, imgRes) }
        }
    }
}