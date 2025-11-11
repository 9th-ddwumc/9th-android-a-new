package com.example.flo.activity

import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flo.R
import com.example.flo.Song
import com.example.flo.SongDatabase
import com.example.flo.databinding.ActivitySongBinding

class SongActivity : AppCompatActivity() {

    lateinit var binding: ActivitySongBinding
    lateinit var songDB: SongDatabase
    private var mediaPlayer: MediaPlayer? = null
    private lateinit var timer: Timer
    private var nowPos = 0
    private val songs = arrayListOf<Song>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySongBinding.inflate(layoutInflater)
        setContentView(binding.root)

        songDB = SongDatabase.getInstance(this)!!
        songs.addAll(songDB.songDao().getSongs())

        val songId = intent.getIntExtra("songId", 1)
        val move = intent.getStringExtra("move")

        nowPos = getPlayingSongPosition(songId)
        if (move == "next") nowPos++
        if (move == "prev") nowPos--

        initSong()
        initClickListeners()
    }

    private fun initSong() {
        val spf = getSharedPreferences("song", MODE_PRIVATE)
        val songId = spf.getInt("songId", 0)

        nowPos = getPlayingSongPosition(songId)

        // MainActivity에서 "이전/다음" 버튼 눌렀을 때 처리
        val move = intent.getStringExtra("move")
        if (move == "next") {
            moveSong(+1)
        } else if (move == "prev") {
            moveSong(-1)
        }

        Log.d("now Song ID", songs[nowPos].id.toString())

        setPlayer(songs[nowPos])
        startTimer()
    }

    private fun startTimer() {
        timer = Timer(songs[nowPos].playTime, songs[nowPos].second, songs[nowPos].isPlaying)
        timer.start()
    }

    private fun initClickListeners() {
        binding.songPlayIb.setOnClickListener { setPlayerStatus(true) }
        binding.songPauseIb.setOnClickListener { setPlayerStatus(false) }
        binding.songNextIb.setOnClickListener { moveSong(+1) }
        binding.songPreviousIb.setOnClickListener { moveSong(-1) }
        binding.songDownIb.setOnClickListener { finish() }
        binding.songLikeIb.setOnClickListener { setLike(songs[nowPos].isLike) }
    }

    private fun setPlayer(song: Song) {
        binding.songTitleTv.text = song.title
        binding.songSingerTv.text = song.singer
        binding.songStartTimeTv.text = String.format("%02d:%02d", song.second / 60, song.second % 60)
        binding.songEndTimeTv.text = String.format("%02d:%02d", song.playTime / 60, song.playTime % 60)
        binding.songAlbumIv.setImageResource(song.coverImg!!)
        binding.songProgressSb.progress = (song.second * 1000 / song.playTime)

        // 기존 미디어 정리
        if (mediaPlayer != null) {
            try {
                mediaPlayer?.stop()
            } catch (_: IllegalStateException) { }
            mediaPlayer?.release()
            mediaPlayer = null
        }

        // 새로운 MediaPlayer 생성
        mediaPlayer = MediaPlayer.create(this, song.music)

        // OnPreparedListener로 start() 처리
        mediaPlayer?.setOnPreparedListener {
            if (song.isPlaying) {
                it.start()
            }
        }

        // MediaPlayer 준비 상태 체크 후 seek
        try {
            mediaPlayer?.seekTo(song.second * 1000)
        } catch (e: IllegalStateException) {
            e.printStackTrace()
        }

        if (song.isLike) {
            binding.songLikeIb.setImageResource(R.drawable.ic_my_like_on)
        } else {
            binding.songLikeIb.setImageResource(R.drawable.ic_my_like_off)
        }

        startTimer()
        setPlayerStatus(song.isPlaying)
    }

    private fun moveSong(direct: Int) {
        if (nowPos + direct < 0 || nowPos + direct >= songs.size) return

        nowPos += direct

        // timer 초기화 확인 후 안전하게 interrupt
        if (::timer.isInitialized) {
            timer.interrupt()
        }

        startTimer()

        mediaPlayer?.release()
        mediaPlayer = null

        setPlayer(songs[nowPos])

        // 이동 후 현재 곡 ID를 SharedPreferences에 저장
        val editor = getSharedPreferences("song", MODE_PRIVATE).edit()
        editor.putInt("songId", songs[nowPos].id)
        editor.apply()
    }

    private fun setPlayerStatus(isPlaying: Boolean) {
        val song = songs[nowPos]
        song.isPlaying = isPlaying

        if (::timer.isInitialized) timer.isPlaying = isPlaying

        if (isPlaying) {
            if (mediaPlayer?.isPlaying == false) {
                try {
                    mediaPlayer?.start()
                } catch (e: IllegalStateException) {
                    Log.e("MediaPlayer", "Cannot start(): ${e.message}")
                }
            }
            binding.songPlayIb.visibility = View.GONE
            binding.songPauseIb.visibility = View.VISIBLE
        } else {
            try {
                if (mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                }
            } catch (e: IllegalStateException) {
                Log.e("MediaPlayer", "Cannot pause(): ${e.message}")
            }
            binding.songPlayIb.visibility = View.VISIBLE
            binding.songPauseIb.visibility = View.GONE
        }
    }

    private fun setLike(isLike: Boolean) {
        val song = songs[nowPos]
        song.isLike = !isLike
        songDB.songDao().updateIsLikeById(!isLike, song.id)
        updateLikeIcon(song.isLike)
    }

    private fun updateLikeIcon(isLike: Boolean) {
        binding.songLikeIb.setImageResource(
            if (isLike) R.drawable.ic_my_like_on else R.drawable.ic_my_like_off
        )
    }

    private fun getPlayingSongPosition(songId: Int): Int {
        return songs.indexOfFirst { it.id == songId }.takeIf { it >= 0 } ?: 0
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format("%02d:%02d", m, s)
    }

    inner class Timer(private val playTime: Int, startSecond: Int, var isPlaying: Boolean) : Thread() {
        private var second = startSecond

        override fun run() {
            try {
                while (second < playTime) {
                    if (isPlaying) {
                        sleep(500)
                        second++
                        runOnUiThread {
                            binding.songProgressSb.progress = (second * 100) / playTime
                            binding.songStartTimeTv.text = formatTime(second)
                        }
                    }
                }
            } catch (e: InterruptedException) {
                Log.d("Timer", "Thread stopped.")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}