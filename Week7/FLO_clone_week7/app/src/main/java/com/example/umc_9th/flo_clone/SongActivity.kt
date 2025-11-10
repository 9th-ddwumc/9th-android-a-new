package com.example.umc_9th.flo_clone

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.IBinder
import android.os.PersistableBundle
import android.view.View
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.umc_9th.flo_clone.databinding.ActivitySongBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withContext
import java.util.ArrayList

class SongActivity: AppCompatActivity() {

    lateinit var binding: ActivitySongBinding

    private var musicService: MusicService? = null
    private var isBound = false
    private var updateJob: Job? = null

    private lateinit var song: Song

    val songs = arrayListOf<Song>()
    private lateinit var songDB: SongDatabase
    var nowPos = 0


    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MusicService.MusicBinder
            musicService = binder.getService()
            isBound = true
            updateUI()
            updateSeekbar()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    private fun updateUI() {
        musicService?.let {
            binding.songTitleTv.text = song.title
            binding.songSingerTv.text = song.singer
            binding.songAlbumIv.setImageResource(song.coverImg!!)
            binding.songLyric1Tv.text = song.lyrics1
            binding.songLyric2Tv.text = song.lyrics2

            binding.songSeekbarSb.max = it.getDuration()
            binding.songEndTimeTv.text = milliTotime(it.getDuration())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySongBinding.inflate(layoutInflater)
        setContentView(binding.root)

        songDB = SongDatabase.getInstance(this)!!
        songs.addAll(songDB.songDao().getSongs())

        val spf = getSharedPreferences("song", MODE_PRIVATE)
        val defaultSongId = songs.firstOrNull()?.id ?: 0
        val songId = spf.getInt("songId", defaultSongId)

        var foundPos = 0
        for (i in 0 until songs.size){
            if (songs[i].id == songId){
                foundPos = i
                break
            }
        }
        nowPos = foundPos
        song = songs[nowPos]


        val musicServiceIntent = Intent(this, MusicService::class.java)
        ContextCompat.startForegroundService(this, musicServiceIntent)
        bindService(musicServiceIntent, connection, Context.BIND_AUTO_CREATE)


        //재생&멈춤 버튼 터치 시 MediaPlayer에 반영

        binding.songPlayIb.setOnClickListener {
            song.isPlaying = true
            lifecycleScope.launch(Dispatchers.IO) {
                songDB.songDao().update(song)
            }

        }
        binding.songPauseIb.setOnClickListener {
            song.isPlaying = false
            lifecycleScope.launch(Dispatchers.IO) {
                songDB.songDao().update(song)
            }
        }

        // 이전 곡, 다음 곡
        binding.songPreviousIb.setOnClickListener {
            moveSong(-1)
        }
        binding.songNextIb.setOnClickListener {
            moveSong(+1)
        }


        //SeekBar 터치 시 MediaPlayer에 영
        binding.songSeekbarSb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    musicService?.seekTo(progress)
                    binding.songStartTimeTv.text = milliTotime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })


        // 버튼 클릭 이벤트
        binding.songDownIb.setOnClickListener {
            finish()
        }

        binding.songRandomIb.setOnClickListener {
            binding.songRandomIb.visibility = View.GONE
            binding.songRandomActIb.visibility = View.VISIBLE
        }

        binding.songRandomActIb.setOnClickListener {
            binding.songRandomActIb.visibility = View.GONE
            binding.songRandomIb.visibility = View.VISIBLE

        }

        binding.songRepeatIb.setOnClickListener {
            binding.songRepeatIb.visibility = View.GONE
            binding.songRepeatActIb.visibility = View.VISIBLE
        }

        binding.songRepeatActIb.setOnClickListener {
            binding.songRepeatActIb.visibility = View.GONE
            binding.songRepeatIb.visibility = View.VISIBLE

        }

        binding.songLikeIb.setOnClickListener {
            song.isLike = !song.isLike

            // DB 업데이트
            lifecycleScope.launch(Dispatchers.IO) {
                songDB.songDao().update(song)
            }
        }
    }

    private fun milliTotime(ms: Int): String {
        val totalSeconds = ms / 1000          // 밀리초 → 초
        val minutes = totalSeconds / 60       // 분
        val seconds = totalSeconds % 60       // 초
        return String.format("%02d:%02d", minutes, seconds) // "분:초" 포맷
    }

    // SongActivity.kt 클래스 내부 (새로 추가)

    private fun moveSong(direct: Int) {
        val nextPos = nowPos + direct

        if (nextPos < 0 || nextPos >= songs.size) {
            return
        }

        song.isPlaying = false
        nowPos = nextPos
        song = songs[nowPos]
        song.isPlaying = true

        val spf = getSharedPreferences("song", MODE_PRIVATE)
        spf.edit().putInt("songId", song.id).apply()

        musicService!!.seekTo(0)
        musicService!!.playMusic()

        updateUI()
    }

    //코루틴을 이용해, 음악 진행도를 SeekBar에 반영
    private fun updateSeekbar() {
        updateJob?.cancel()
        updateJob = lifecycleScope.launch(Dispatchers.Main) {
            while (isBound) {
                delay(100)
                val currentPosition = musicService!!.getCurrentPosition()
                binding.songSeekbarSb.progress = currentPosition
                binding.songStartTimeTv.text = milliTotime(currentPosition)

                if (song.isPlaying) {
                    musicService?.playMusic()

                    binding.songPlayIb.visibility = View.GONE
                    binding.songPauseIb.visibility = View.VISIBLE
                }
                else {
                    musicService?.pauseMusic()

                    binding.songPauseIb.visibility = View.GONE
                    binding.songPlayIb.visibility = View.VISIBLE
                }
            }
        }
    }
}