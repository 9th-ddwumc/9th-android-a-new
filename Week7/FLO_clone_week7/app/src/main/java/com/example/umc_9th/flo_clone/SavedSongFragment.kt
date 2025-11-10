package com.example.umc_9th.flo_clone

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.umc_9th.flo_clone.databinding.FragmentLockerSavedsongBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.Serializable
import java.util.ArrayList

class SavedSongFragment: Fragment() {

    lateinit var binding: FragmentLockerSavedsongBinding

    private lateinit var songDB: SongDatabase
    private lateinit var lockerSongAdapter: LockerSongRVAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLockerSavedsongBinding.inflate(inflater, container, false)

        songDB = SongDatabase.getInstance(requireContext())!!

        val emptyList = ArrayList<Song>()
        lockerSongAdapter = LockerSongRVAdapter(emptyList)
        binding.savedsongRv.adapter = lockerSongAdapter
        binding.savedsongRv.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

        return binding.root
    }

    override fun onStart() {
        super.onStart()

        lifecycleScope.launch(Dispatchers.IO) {

            val likedSongs = songDB.songDao().getLikedSongs(true)

            withContext(Dispatchers.Main) {
                lockerSongAdapter.addSongs(likedSongs)
            }
        }
    }
}