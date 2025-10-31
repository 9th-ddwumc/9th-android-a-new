package com.example.flo.VPAdapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.flo.fragment.BannerFragment

class BannerVPAdapter(
    fragment: Fragment,
    private val imageResIds: List<Int>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = imageResIds.size

    override fun createFragment(position: Int): Fragment {
        // Create a new BannerFragment for the image at this position
        return BannerFragment.Companion.newInstance(imageResIds[position])
    }
}