package com.example.flo.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.flo.R
import com.example.flo.VPAdapter.AlbumVPAdapter
import com.example.flo.activity.MainActivity
import com.example.flo.databinding.FragmentAlbumBinding
import com.example.flo.model.Album
import com.example.flo.room.AlbumDatabase
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson

class AlbumFragment : Fragment() {
    private lateinit var binding: FragmentAlbumBinding
    private val information = arrayListOf("수록곡", "상세정보", "영상")

    private var isLiked: Boolean = false
    private lateinit var albumDB: AlbumDatabase
    private var currentAlbumId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAlbumBinding.inflate(inflater, container, false)

        albumDB = AlbumDatabase.getInstance(requireContext())!!

        val album = arguments?.getSerializable("album") as? Album
        if (album == null) {
            return binding.root
        }

        var storedAlbum = albumDB.albumDao().getAlbumById(album.id)

        if (storedAlbum == null) {
            // 처음 보는 앨범이면 DB에 저장하고, 생성된 id를 currentAlbumId로 기억
            albumDB.albumDao().insert(album)
            val lastId = albumDB.albumDao().getLastInsertedId()
            currentAlbumId = lastId
            storedAlbum = albumDB.albumDao().getAlbumById(lastId)
        } else {
            // 이미 존재하면 그 id를 currentAlbumId로 고정
            currentAlbumId = storedAlbum.id
        }

        isLiked = storedAlbum?.isLike ?: false

        setViews(requireNotNull(storedAlbum))
        initViewPager()
        setClickListeners()

        return binding.root
    }

    override fun onResume() {
        super.onResume()

        if (currentAlbumId == -1) return

        val storedAlbum = albumDB.albumDao().getAlbumById(currentAlbumId)
        if (storedAlbum != null) {
            isLiked = storedAlbum.isLike
            if (isLiked) {
                binding.albumLikeIb.setImageResource(R.drawable.ic_my_like_on)
            } else {
                binding.albumLikeIb.setImageResource(R.drawable.ic_my_like_off)
            }
        }
    }

    private fun setViews(album: Album) {
        binding.albumTitleTv.text = album.title.toString()
        binding.albumSingerTv.text = album.singer.toString()
        album.coverImg?.let { binding.albumImgIv.setImageResource(it) }

        if(isLiked) {
            binding.albumLikeIb.setImageResource(R.drawable.ic_my_like_on)
        } else {
            binding.albumLikeIb.setImageResource(R.drawable.ic_my_like_off)
        }
    }

    private fun setClickListeners() {

        //set click listener
        binding.albumBackIb.setOnClickListener {
            (context as MainActivity).supportFragmentManager.beginTransaction()
                .replace(R.id.main_frm, HomeFragment())
                .commitAllowingStateLoss()
        }

        binding.albumLikeIb.setOnClickListener {
            if (currentAlbumId == -1) return@setOnClickListener
            isLiked = !isLiked
            albumDB.albumDao().updateIsLikeById(isLiked, currentAlbumId)

            // 최신 DB 상태 즉시 반영
            val refreshedAlbum = albumDB.albumDao().getAlbumById(currentAlbumId)
            isLiked = refreshedAlbum?.isLike ?: isLiked

            if (isLiked) {
                binding.albumLikeIb.setImageResource(R.drawable.ic_my_like_on)
            } else {
                binding.albumLikeIb.setImageResource(R.drawable.ic_my_like_off)
            }

            android.util.Log.d("AlbumLike", "Album ID: $currentAlbumId, isLiked: $isLiked")
        }
    }

    private fun initViewPager() {
        //init viewpager
        val albumAdapter = AlbumVPAdapter(this)

        binding.albumContentVp.adapter = albumAdapter
        TabLayoutMediator(binding.albumContentTb, binding.albumContentVp) { tab, position ->
            tab.text = information[position]
        }.attach()
    }
}