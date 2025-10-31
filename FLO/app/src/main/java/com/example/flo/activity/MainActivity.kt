package com.example.flo.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.flo.fragment.HomeFragment
import com.example.flo.fragment.LockerFragment
import com.example.flo.fragment.LookFragment
import com.example.flo.R
import com.example.flo.fragment.SearchFragment
import com.example.flo.Song
import com.example.flo.activity.SongActivity
import com.example.flo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentSong: Song? = null
    private var isPlaying = false
    private var handler = Handler(Looper.getMainLooper())
    private var ticker: Runnable? = null

    private val lilac = Song(
        title = "LILAC",
        singer = "아이유 (IU)",
        coverImg = R.drawable.img_album_exp2,
        playTime = 180,
        second = 0,
        isPlaying = false,
        music = "",
        isLike = false
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySongToMiniPlayer(lilac)

        binding.mainMiniSeekbar.max = 1000
        binding.mainMiniSeekbar.progress = 0

        binding.mainPlayIv?.setOnClickListener {
            isPlaying = true
            togglePlayPauseUI()
            startSeekBarTicker()
        }

        binding.mainPauseIv?.setOnClickListener {
            isPlaying = false
            togglePlayPauseUI()
            stopSeekBarTicker()
        }

        binding.mainPlayerCl.setOnClickListener {
            val song = currentSong ?: lilac
            val seconds = progressToSeconds(song.playTime, binding.mainMiniSeekbar.progress)
            val songForIntent = song.copy(second = seconds, isPlaying = isPlaying)

            val intent = Intent(this, SongActivity::class.java)
            intent.putExtra("song", songForIntent)
            startActivity(intent)
        }

        initBottomNavigation()
    }

    private fun applySongToMiniPlayer(song: Song) {
        currentSong = song
        binding.mainPlayingTitleTv.text = song.title
        binding.mainPlayingSingerTv.text = song.singer
        binding.mainMiniSeekbar.progress = secondsToProgress(song.playTime, song.second)
        togglePlayPauseUI()
    }

    private fun togglePlayPauseUI() {
        binding.mainPlayIv?.visibility = if (isPlaying) View.GONE else View.VISIBLE
        binding.mainPauseIv?.visibility = if (isPlaying) View.VISIBLE else View.GONE
    }

    private fun startSeekBarTicker() {
        stopSeekBarTicker()
        val duration = currentSong?.playTime ?: lilac.playTime
        var second = currentSong?.second ?: 0

        ticker = object : Runnable {
            override fun run() {
                if (!isPlaying) return
                second += 1
                if (second > duration) {
                    isPlaying = false
                    togglePlayPauseUI()
                    stopSeekBarTicker()
                    return
                }
                currentSong = (currentSong ?: lilac).copy(second = second)
                binding.mainMiniSeekbar.progress = secondsToProgress(duration, second)
                handler.postDelayed(this, 1000L)
            }
        }
        handler.post(ticker!!)
    }

    private fun stopSeekBarTicker() {
        ticker?.let { handler.removeCallbacks(it) }
        ticker = null
    }

    private fun secondsToProgress(duration: Int, seconds: Int): Int {
        return if (duration > 0) (seconds * 1000 / duration).coerceIn(0, 1000) else 0
    }

    private fun progressToSeconds(duration: Int, progress: Int): Int {
        return if (duration > 0) (progress * duration / 1000).coerceIn(0, duration) else 0
    }

    fun updateMiniPlayer(song: Song) {
        applySongToMiniPlayer(song)
        if (song.isPlaying) startSeekBarTicker() else stopSeekBarTicker()
        binding.mainPlayerCl.visibility = View.VISIBLE
    }

    fun updateMiniPlayerProgress(progress: Int) {
        binding.mainMiniSeekbar.progress = progress
    }

    private fun initBottomNavigation() {
        val homeFragment = HomeFragment().apply {
            arguments = Bundle().apply { putSerializable("Lilac", lilac) }
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.main_frm, homeFragment)
            .commitAllowingStateLoss()

        binding.mainBnv.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.homeFragment -> {
                    val fragment = HomeFragment().apply {
                        arguments = Bundle().apply { putSerializable("Lilac", lilac) }
                    }
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, fragment)
                        .commitAllowingStateLoss()
                    true
                }
                R.id.lookFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, LookFragment())
                        .commitAllowingStateLoss()
                    true
                }
                R.id.searchFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, SearchFragment())
                        .commitAllowingStateLoss()
                    true
                }
                R.id.lockerFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, LockerFragment())
                        .commitAllowingStateLoss()
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopSeekBarTicker()
    }
}