package com.example.flo.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.flo.VPAdapter.LockerVPAdapter
import com.example.flo.databinding.FragmentLockerBinding
import com.google.android.material.tabs.TabLayoutMediator
import android.content.Intent
import com.example.flo.activity.LoginActivity

class LockerFragment: Fragment() {

    lateinit var binding: FragmentLockerBinding

    private val tabInfo = arrayListOf("저장한 곡", "음악 파일", "저장한 앬범")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLockerBinding.inflate(inflater, container, false)

        val lockerAdapter = LockerVPAdapter(this)
        binding.lockerVp.adapter = lockerAdapter
        TabLayoutMediator(binding.lockerTb, binding.lockerVp) { tab, position ->
            tab.text = tabInfo[position]
        }.attach()

        // 로그인 버튼 클릭 시 LoginActivity로 이동
        binding.lockerLoginTv.setOnClickListener {
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
        }

        return binding.root
    }
}