package com.example.flo.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.flo.model.Album
import com.example.flo.RVAdapter.AlbumLockerRVAdapter
import com.example.flo.R
import com.example.flo.databinding.FragmentLockerSavedalbumBinding
import com.example.flo.room.AlbumDatabase

class SavedAlbumFragment : Fragment() {

    private var _binding: FragmentLockerSavedalbumBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: AlbumLockerRVAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLockerSavedalbumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val albumDB = AlbumDatabase.getInstance(requireContext())!!
        val likedAlbums = albumDB.albumDao().getLikedAlbums() // isLike = true인 앨범만 가져오기

        adapter = AlbumLockerRVAdapter().apply {
            setMyItemClickListener(object : AlbumLockerRVAdapter.MyItemClickListener {
                override fun onRemoveAlbum(position: Int) {
                    val album = adapter.getAlbums()[position]
                    album.isLike = false
                    albumDB.albumDao().updateIsLikeById(false, album.id)
                    removeAlbum(position)
                }

                override fun onClick(position: Int) {
                    // 클릭 이벤트
                }
            })
        }

        binding.savedalbumRv.layoutManager = LinearLayoutManager(requireContext())
        binding.savedalbumRv.setHasFixedSize(true)
        binding.savedalbumRv.adapter = adapter

        adapter.addAlbums(ArrayList(likedAlbums))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}