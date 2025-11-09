package com.example.flo.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.flo.R
import com.example.flo.Song
import com.example.flo.RVAdapter.SongRVAdapter
import com.example.flo.SongDatabase
import com.example.flo.databinding.FragmentLockerSavedsongBinding

class SavedSongFragment : Fragment() {

    private var _binding: FragmentLockerSavedsongBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLockerSavedsongBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val songDB = SongDatabase.getInstance(requireContext())!!
        val likedSongs = songDB.songDao().getLikedSongs(true) // isLike = true 인 노래만

        if (likedSongs.isNotEmpty()) {
            binding.savedsongRv.layoutManager = LinearLayoutManager(requireContext())
            binding.savedsongRv.adapter = SongRVAdapter(requireContext(), likedSongs)
        } else {
            binding.savedsongRv.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}