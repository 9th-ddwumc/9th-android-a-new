package com.example.flo.activity

import android.content.Intent
import android.media.MediaPlayer
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import com.example.flo.R
import com.example.flo.Song
import com.example.flo.SongDatabase
import com.example.flo.databinding.ActivityMainBinding
import com.example.flo.fragment.*

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    private var song: Song = Song()
    private val handler = Handler(Looper.getMainLooper())
    private var isUpdatingSeekBar = false
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_FLO)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 앱 실행 시 이전 재생 정보 초기화 (자동재생 방지)
        val prefs = getSharedPreferences("song", MODE_PRIVATE)
        prefs.edit().clear().apply()

        inputDummySongs()
        inputDummyAlbums()
        initBottomNavigation()

        // 미니 플레이어 클릭 시 SongActivity로 이동
        binding.mainPlayerCl.setOnClickListener {
            val editor = getSharedPreferences("song", MODE_PRIVATE).edit()
            editor.putInt("songId", song.id)
            editor.apply()

            val intent = Intent(this, SongActivity::class.java)
            intent.putExtra("songId", song.id)
            startActivity(intent)
        }

        // 다음/이전곡 버튼 클릭 시 미니플레이어 업데이트
        binding.mainPlayNextIv.setOnClickListener {
            val songDB = SongDatabase.getInstance(this)!!
            val songs: List<Song> = songDB.songDao().getSongs()
            val currentIndex = songs.indexOfFirst { s: Song -> s.id == song.id }
            if (currentIndex != -1 && currentIndex < songs.size - 1) {
                song = songs[currentIndex + 1]
                setMiniPlayer(song)
                val editor = getSharedPreferences("song", MODE_PRIVATE).edit()
                editor.putInt("songId", song.id)
                editor.apply()
            }
        }

        binding.mainPlayPreviousIv.setOnClickListener {
            val songDB = SongDatabase.getInstance(this)!!
            val songs: List<Song> = songDB.songDao().getSongs()
            val currentIndex = songs.indexOfFirst { s: Song -> s.id == song.id }
            if (currentIndex > 0) {
                song = songs[currentIndex - 1]
                setMiniPlayer(song)
                val editor = getSharedPreferences("song", MODE_PRIVATE).edit()
                editor.putInt("songId", song.id)
                editor.apply()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val spf = getSharedPreferences("song", MODE_PRIVATE)
        val songId = spf.getInt("songId", 1)
        val songDB = SongDatabase.getInstance(this)!!
        song = songDB.songDao().getSong(songId)
        setMiniPlayer(song)
    }

    private fun initBottomNavigation() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_frm, HomeFragment())
            .commitAllowingStateLoss()

        binding.mainBnv.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.homeFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, HomeFragment())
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

    private fun setMiniPlayer(song: Song) {
        binding.mainPlayingTitleTv.text = song.title
        binding.mainPlayingSingerTv.text = song.singer
        binding.mainMiniSeekbar.progress = (song.second * 100) / song.playTime

        mediaPlayer?.release()
        if (song.music != 0) {
            mediaPlayer = MediaPlayer.create(this, song.music)
            mediaPlayer?.seekTo(song.second * 1000)
        } else {
            mediaPlayer = null
            Log.e("MainActivity", "music 리소스 ID가 0입니다: ${song.title}")
        }

        updatePlayPauseIcon(song.isPlaying)

        binding.mainPlayIv.setOnClickListener {
            song.isPlaying = true
            updatePlayPauseIcon(true)
            mediaPlayer?.start()
            startSeekBarUpdate()
        }

        binding.mainPauseIv.setOnClickListener {
            song.isPlaying = false
            updatePlayPauseIcon(false)
            mediaPlayer?.pause()
            stopSeekBarUpdate()
        }
    }

    private fun updatePlayPauseIcon(isPlaying: Boolean) {
        binding.mainPlayIv.visibility = if (isPlaying) View.GONE else View.VISIBLE
        binding.mainPauseIv.visibility = if (isPlaying) View.VISIBLE else View.GONE
    }

    private fun startSeekBarUpdate() {
        if (isUpdatingSeekBar) return
        isUpdatingSeekBar = true

        handler.post(object : Runnable {
            override fun run() {
                if (song.isPlaying) {
                    song.second += 1

                    // 진행도 계산
                    val progress = (song.second * 100) / song.playTime
                    binding.mainMiniSeekbar.progress = progress.coerceIn(0, 100)

                    // 시간이 다 되면 정지 처리
                    if (song.second >= song.playTime) {
                        song.isPlaying = false
                        updatePlayPauseIcon(false)
                        isUpdatingSeekBar = false
                    } else {
                        // 1초마다 반복
                        handler.postDelayed(this, 1000)
                    }
                } else {
                    // 일시정지 시 갱신 멈춤
                    isUpdatingSeekBar = false
                }
            }
        })
    }

    private fun stopSeekBarUpdate() {
        handler.removeCallbacksAndMessages(null)
        isUpdatingSeekBar = false
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.pause()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    // --- 더미 데이터 입력 ---
    private fun inputDummySongs() {
        val songDB = SongDatabase.getInstance(this)!!
        val songs: List<Song> = songDB.songDao().getSongs()
        if (songs.isNotEmpty()) return

        val sampleSongs = listOf(
            Song("Lilac", "아이유 (IU)", 0, 200, false, R.raw.music_lilac, R.drawable.img_album_exp2, false),
            Song("Flu", "아이유 (IU)", 0, 200, false, R.raw.music_flu, R.drawable.img_album_exp2, false),
            Song("Butter", "방탄소년단 (BTS)", 0, 190, false, R.raw.music_butter, R.drawable.img_album_exp, false),
            Song("Next Level", "에스파 (AESPA)", 0, 210, false, R.raw.music_next, R.drawable.img_album_exp3, false),
            Song("Boy with Luv", "방탄소년단 (BTS)", 0, 230, false, R.raw.music_boy, R.drawable.img_album_exp4, false),
            Song("BBoom BBoom", "모모랜드 (MOMOLAND)", 0, 240, false, R.raw.music_bboom, R.drawable.img_album_exp5, false)
        )
        sampleSongs.forEach { songDB.songDao().insert(it) }
    }

    private fun inputDummyAlbums() {
        val songDB = SongDatabase.getInstance(this)!!
        val albums = songDB.albumDao().getAlbums()
        if (albums.isNotEmpty()) return

        songDB.albumDao().insert(com.example.flo.model.Album(0, "IU 5th Album 'LILAC'", "아이유 (IU)", R.drawable.img_album_exp2, false))
        songDB.albumDao().insert(com.example.flo.model.Album(0, "Butter", "방탄소년단 (BTS)", R.drawable.img_album_exp, false))
        songDB.albumDao().insert(com.example.flo.model.Album(0, "Next Level Remixes", "에스파 (AESPA)", R.drawable.img_album_exp3, false))
        songDB.albumDao().insert(com.example.flo.model.Album(0, "MAP OF THE SOUL : PERSONA", "방탄소년단 (BTS)", R.drawable.img_album_exp4, false))
        songDB.albumDao().insert(com.example.flo.model.Album(0, "GREAT!", "모모랜드 (MOMOLAND)", R.drawable.img_album_exp5, false))
    }
}