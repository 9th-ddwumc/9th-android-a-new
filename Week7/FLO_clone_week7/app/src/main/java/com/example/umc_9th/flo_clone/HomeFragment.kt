//package com.example.umc_9th.flo_clone
//
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.fragment.app.Fragment
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.viewpager2.widget.ViewPager2
//import com.example.umc_9th.flo_clone.databinding.FragmentHomeBinding
//
//class HomeFragment: Fragment() {
//    lateinit var binding: FragmentHomeBinding
//
//    private lateinit var albumData: ArrayList<Album>
//    private lateinit var bannerAdapter: BannerVPAdapter
//
//    private val bannerHandler = Handler(Looper.getMainLooper())
//    private var currentBannerPage = 0
//
//    private val bannerAutoSlide = object : Runnable {
//        override fun run() {
//            if (bannerAdapter.itemCount > 0) {
//                currentBannerPage = (currentBannerPage + 1) % bannerAdapter.itemCount
//                binding.homeBannerVp.setCurrentItem(currentBannerPage, true)
//            }
//            bannerHandler.postDelayed(this, 3000) // 3초 간격
//        }
//    }
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        binding = FragmentHomeBinding.inflate(inflater, container, false)
//
//
//        val albumData = arguments?.getSerializable("albumData") as ArrayList<Album>
//
//        val albumRVAdapter = AlbumRVAdapter(albumData)
//        binding.homeTodayMusicRv.adapter = albumRVAdapter
//        binding.homeTodayMusicRv.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
//
//        albumRVAdapter.setMyItemClickListener(object : AlbumRVAdapter.MyItemClickListener{
//            override fun onItemClick(album: Album) {
//                val albumFragment = AlbumFragment()
//                val bundle = Bundle()
//                bundle.putSerializable("album", album)
//                albumFragment.arguments = bundle
//
//                parentFragmentManager.beginTransaction()
//                    .replace(R.id.main_frm, albumFragment)
//                    .addToBackStack(null)
//                    .commit()
//            }
//        })
//
//        albumRVAdapter.setPlayButtonClickListener(object : AlbumRVAdapter.PlayButtonClickListener{
//            override fun onPlayBtnClick(album: Album) {
//                val mainActivity = activity as MainActivity
//
//                mainActivity.binding.mainPlayingTitleTv.text = album.songList[0].title
//                mainActivity.binding.mainPlayingSingerTv.text = album.songList[0].singer
//            }
//        })
//
//
//        bannerAdapter = BannerVPAdapter(this)
//        val indicator = binding.homeBannerIndicator
//
//        bannerAdapter.addFragment(BannerFragment(R.drawable.img_first_album_default))
//        bannerAdapter.addFragment(BannerFragment(R.drawable.img_first_album_default))
//        bannerAdapter.addFragment(BannerFragment(R.drawable.img_first_album_default))
//        binding.homeBannerVp.adapter = bannerAdapter
//        indicator.setViewPager(binding.homeBannerVp)
//
//        binding.homeBannerVp.orientation = ViewPager2.ORIENTATION_HORIZONTAL
//        binding.homeBannerVp.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
//            override fun onPageSelected(position: Int) {
//                super.onPageSelected(position)
//                currentBannerPage = position
//                bannerHandler.removeCallbacks(bannerAutoSlide)
//                bannerHandler.postDelayed(bannerAutoSlide, 3000)
//            }
//        })
//
//        return binding.root
//    }
//
//    override fun onResume() {
//        super.onResume()
//        bannerHandler.postDelayed(bannerAutoSlide, 3000)
//    }
//
//    override fun onPause() {
//        super.onPause()
//        bannerHandler.removeCallbacks(bannerAutoSlide)
//    }
//
//    override fun onDestroyView() {
//        bannerHandler.removeCallbacks(bannerAutoSlide)
//        super.onDestroyView()
//    }
//}