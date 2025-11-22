package com.example.flo.VPAdapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.flo.fragment.BannerFragment

class BannerVPAdapter(
    fragment: Fragment,
    private val bannerImages: List<Int>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = bannerImages.size

    override fun createFragment(position: Int): Fragment {
        // 각 포지션마다 배너 이미지를 전달
        return BannerFragment.newInstance(bannerImages[position])
    }
}