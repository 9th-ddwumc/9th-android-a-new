package com.example.flo.fragment

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.flo.Album
import com.example.flo.RVAdapter.AlbumRVAdapter
import com.example.flo.VPAdapter.BannerVPAdapter
import com.example.flo.R
import com.example.flo.Song
import com.example.flo.activity.MainActivity
import com.example.flo.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val albumDatas = ArrayList<Album>()

    private lateinit var bannerAdapter: BannerVPAdapter
    private val bannerHandler = Handler(Looper.getMainLooper())
    private val bannerSlide = object : Runnable {
        override fun run() {
            val vp = binding.homeBannerVp
            if (bannerAdapter.itemCount > 0) {
                val next = (vp.currentItem + 1) % bannerAdapter.itemCount
                vp.setCurrentItem(next, true)
            }
            bannerHandler.postDelayed(this, 3000) // 3초 간격
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        // 더미 앨범 데이터
        albumDatas.apply {
            add(Album("Butter", "방탄소년단 (BTS)", R.drawable.img_album_exp))
            add(Album("LILAC", "아이유 (IU)", R.drawable.img_album_exp2))
            add(Album("Next Level", "에스파 (AESPA)", R.drawable.img_album_exp3))
            add(Album("Boy with Luv", "방탄소년단 (BTS)", R.drawable.img_album_exp4))
            add(Album("BBoom BBoom", "모모랜드 (MOMOLAND)", R.drawable.img_album_exp5))
            add(Album("Weekend", "태연 (Tae Yeon)", R.drawable.img_album_exp6))
        }

        // 오늘 발매 앨범 RecyclerView (가로)
        val albumRVAdapter = AlbumRVAdapter(
            albumList = albumDatas,
            onItemClick = { clickedAlbum ->
                val albumFragment = AlbumFragment().apply {
                    arguments = Bundle().apply { putSerializable("Lilac", clickedAlbum) }
                }
                parentFragmentManager.beginTransaction()
                    .replace(R.id.main_frm, albumFragment)
                    .addToBackStack(null)
                    .commit()
            },
            onPlayClick = { album ->
                val first = album.songs?.firstOrNull()
                val song = Song(
                    title = first?.title ?: album.title,
                    singer = first?.singer ?: album.singer,
                    second = first?.second ?: 0,
                    playTime = first?.playTime ?: 180,
                    isPlaying = false,
                    music = first?.music ?: "",
                    coverImg = album.coverImg,
                    isLike = false
                )
                (activity as? MainActivity)?.updateMiniPlayer(song)
            }
        )
        binding.homeTodayMusicAlbumRv.apply {
            adapter = albumRVAdapter
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            setHasFixedSize(true)
        }

        // 배너 + 인디케이터 + 자동 슬라이드
        val bannerImages = listOf(
            R.drawable.img_first_album_default,
            R.drawable.img_first_album_default,
            R.drawable.img_first_album_default
        )
        bannerAdapter = BannerVPAdapter(this, bannerImages)
        binding.homeBannerVp.apply {
            adapter = bannerAdapter
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            // 사용자가 스와이프하면 타이머 리셋
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    bannerHandler.removeCallbacks(bannerSlide)
                    bannerHandler.postDelayed(bannerSlide, 3000)
                }
            })
        }
        binding.homeBannerIndicator.setViewPager(binding.homeBannerVp)

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        // 화면 복귀 시 자동 슬라이드 재개
        bannerHandler.removeCallbacks(bannerSlide)
        bannerHandler.postDelayed(bannerSlide, 3000)
    }

    override fun onPause() {
        super.onPause()
        // 화면 이탈 시 자동 슬라이드 중지
        bannerHandler.removeCallbacks(bannerSlide)
    }

    override fun onDestroyView() {
        bannerHandler.removeCallbacks(bannerSlide)
        _binding = null
        super.onDestroyView()
    }
}