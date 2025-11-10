package com.example.umc_9th.flo_clone

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.view.View
import android.widget.SeekBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.umc_9th.flo_clone.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding

    private lateinit var songDB: SongDatabase
    private var songs = arrayListOf<Song>()
    private var nowPos = 0
    private lateinit var song: Song


    private var musicService: MusicService? = null
    private var isBound = false
    private var updateJob: Job? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service : IBinder) {
            val binder = service as MusicService.MusicBinder
            musicService = binder.getService()
            isBound = true
            updateUI()
            updateSeekbar()
        }

        private fun updateUI() {
            musicService?.let {
                binding.mainSeekbarSb.max = it.getDuration()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        songDB = SongDatabase.getInstance(this)!!
        songs.addAll(songDB.songDao().getSongs())

        inputDummySongs()
        inputDummyAlbums()

        binding.mainPlayerCl.setOnClickListener {
            val editor = getSharedPreferences("song", MODE_PRIVATE).edit()
            editor.putInt("songId",song.id)
            editor.apply()

            val intent = Intent(this, SongActivity::class.java)
            startActivity(intent)
        }

        val musicServiceIntent = Intent(this, MusicService::class.java)
        ContextCompat.startForegroundService(this, musicServiceIntent)
        bindService(musicServiceIntent, connection, Context.BIND_AUTO_CREATE)


        initBottomNavigation()
    }

    override fun onStart() {
        super.onStart()

        lifecycleScope.launch(Dispatchers.IO) {
            val spf = getSharedPreferences("song", MODE_PRIVATE)
            val songId = spf.getInt("songId", 0)
            val loadedSong = if (songId == 0) {
                songDB.songDao().getSong(1) ?: songs.firstOrNull()
            } else {
                songDB.songDao().getSong(songId)
            }

            withContext(Dispatchers.Main) {
                if (loadedSong != null) {
                    song = loadedSong
                    nowPos = getPlayingSongPosition(song.id)

                    setPlayer(song)
                }
            }
        }
    }

    private fun getPlayingSongPosition(songId: Int): Int{
        for (i in 0 until songs.size){
            if (songs[i].id == songId){
                return i
            }
        }
        return 0
    }

    private fun initBottomNavigation() {
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.main_frm, HomeFragment())
//            .commitAllowingStateLoss()

        binding.mainBnv.setOnItemSelectedListener { item ->

            when (item.itemId) {

//                R.id.homeFragment -> {
//                    supportFragmentManager.beginTransaction()
//                        .replace(R.id.main_frm, HomeFragment())
//                        .commitAllowingStateLoss()
//                    return@setOnItemSelectedListener true
//                }

                R.id.lookFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, LookFragment())
                        .commitAllowingStateLoss()
                    return@setOnItemSelectedListener true
                }

                R.id.searchFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, SearchFragment())
                        .commitAllowingStateLoss()
                    return@setOnItemSelectedListener true
                }

                R.id.lockerFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, LockerFragment())
                        .commitAllowingStateLoss()
                    return@setOnItemSelectedListener true
                }
            }
            false
            }

            binding.mainPreviousIb.setOnClickListener {
                moveSong(-1)
            }
            binding.mainNextIb.setOnClickListener {
                moveSong(+1)
        }

        binding.mainSeekbarSb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    musicService?.seekTo(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        //재생&멈춤 버튼 터치 시 MediaPlayer에 반영
        binding.mainPlayIb.setOnClickListener {
            musicService?.playMusic()
        }
        binding.mainPauseIb.setOnClickListener {
            musicService?.pauseMusic()
        }
    }

    private fun updateSeekbar() {
        updateJob?.cancel()
        updateJob = lifecycleScope.launch(Dispatchers.Main) {
            while (isBound) {
                delay(100)
                val currentPosition = musicService!!.getCurrentPosition()
                binding.mainSeekbarSb.progress = currentPosition

                if (musicService!!.isPlaying()) {
                    song.isPlaying = true
                    lifecycleScope.launch(Dispatchers.IO) {
                        songDB.songDao().update(song)
                    }
                    binding.mainPlayIb.visibility = View.GONE
                    binding.mainPauseIb.visibility = View.VISIBLE
                }
                else {
                    song.isPlaying = true
                    lifecycleScope.launch(Dispatchers.IO) {
                        songDB.songDao().update(song)
                    }
                    binding.mainPauseIb.visibility = View.GONE
                    binding.mainPlayIb.visibility = View.VISIBLE
                }

            }

        }
    }

    private fun setPlayer(song: Song){
        binding.mainPlayingTitleTv.text = song.title
        binding.mainPlayingSingerTv.text = song.singer
    }

    private fun moveSong(direct: Int) {
        val nextPos = nowPos + direct

        if (nextPos < 0) {
            return
        }

        if (nextPos >= songs.size) {
            return
        }
        song.isPlaying = false
        nowPos = nextPos
        song = songs[nowPos]
        song.isPlaying = true

        val spf = getSharedPreferences("song", MODE_PRIVATE)
        spf.edit().putInt("songId", song.id).apply()

        setPlayer(song)

        musicService!!.seekTo(0)
        musicService!!.playMusic()

        updateUI()

    }

    private fun updateUI() {
        musicService?.let {
            binding.mainSeekbarSb.max = it.getDuration()
        }
    }

    private fun inputDummySongs(){
        val songDB = SongDatabase.getInstance(this)!!
        val songDao = songDB.songDao()
        val songs = songDao.getSongs()

        if (songs.isNotEmpty()) return

        // Song(title, singer, second, playTime, isPlaying, music, coverImg, isLike, lyrics1, lyrics2)

        // --- 앨범 0: Butter (방탄소년단 (BTS)) ---
        songDao.insert(
            Song(
                title = "Butter", singer = "방탄소년단 (BTS)", second = 0, playTime = 164, // 02:44
                isPlaying = false, music = "music_butter", coverImg = R.drawable.img_album_exp, isLike = false,
                lyrics1 = "Smooth like butter", lyrics2 = "like a criminal undercover"
            )
        )
        songDao.insert(
            Song(
                title = "Butter (Hotter Remix)", singer = "방탄소년단 (BTS)", second = 0, playTime = 167, // 02:47
                isPlaying = false, music = "music_butter_hotter", coverImg = R.drawable.img_album_exp, isLike = false,
                lyrics1 = "Smooth like butter", lyrics2 = "like a criminal undercover"
            )
        )
        songDao.insert(
            Song(
                title = "Butter (Sweeter Remix)", singer = "방탄소년단 (BTS)", second = 0, playTime = 144, // 02:4 -> 02:24로 가정 (2:04는 124초)
                isPlaying = false, music = "music_butter_sweeter", coverImg = R.drawable.img_album_exp, isLike = false,
                lyrics1 = "Smooth like butter", lyrics2 = "like a criminal undercover"
            )
        )
        songDao.insert(
            Song(
                title = "Butter (Cooler Remix)", singer = "방탄소년단 (BTS)", second = 0, playTime = 161, // 02:41
                isPlaying = false, music = "music_butter_cooler", coverImg = R.drawable.img_album_exp, isLike = false,
                lyrics1 = "Smooth like butter", lyrics2 = "like a criminal undercover"
            )
        )
        songDao.insert(
            Song(
                title = "Butter (Instrumental)", singer = "방탄소년단 (BTS)", second = 0, playTime = 162, // 02:42
                isPlaying = false, music = "music_butter_inst", coverImg = R.drawable.img_album_exp, isLike = false,
                lyrics1 = "", lyrics2 = ""
            )
        )

        // --- 앨범 1: LILAC (아이유 (IU)) ---
        songDao.insert(
            Song(
                title = "라일락", singer = "아이유 (IU)", second = 0, playTime = 219, // 03:39
                isPlaying = false, music = "music_lilac", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "나리는 꽃가루에", lyrics2 = "눈이 따끔해 아야"
            )
        )
        songDao.insert(
            Song(
                title = "Flu", singer = "아이유 (IU)", second = 0, playTime = 188, // 03:08
                isPlaying = false, music = "music_flu", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "Doc I'm feeling bad", lyrics2 = "미열이 흐르고 또 어질어질해"
            )
        )
        songDao.insert(
            Song(
                title = "Coin", singer = "아이유 (IU)", second = 0, playTime = 193, // 03:13
                isPlaying = false, music = "music_coin", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "강자에게 더 세게 I love gamble", lyrics2 = "과감할수록 신세계 On my table"
            )
        )
        songDao.insert(
            Song(
                title = "봄 안녕 봄", singer = "아이유 (IU)", second = 0, playTime = 324, // 05:24
                isPlaying = false, music = "music_spring_bye", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "아프던 너의 이름도", lyrics2 = "이제는 미련이 아냐"
            )
        )
        songDao.insert(
            Song(
                title = "Celebrity", singer = "아이유 (IU)", second = 0, playTime = 195, // 03:15
                isPlaying = false, music = "music_celebrity", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "세상의 모서리", lyrics2 = "구부정하게 커버린"
            )
        )
        songDao.insert(
            Song(
                title = "돌림노래 (Feat. DEAN)", singer = "아이유 (IU)", second = 0, playTime = 189, // 03:09
                isPlaying = false, music = "music_round_song", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "죄책감 없이 밤늦게 전화해도 돼", lyrics2 = "(그 다음 날) 기억도 못 할 헛소릴 뱉어도 돼"
            )
        )
        songDao.insert(
            Song(
                title = "빈 컵 (Empty Cup)", singer = "아이유 (IU)", second = 0, playTime = 139, // 02:19
                isPlaying = false, music = "music_empty_cup", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "창백한 눈으로 날 바라보는", lyrics2 = "넌 변함 없이 빛나"
            )
        )
        songDao.insert(
            Song(
                title = "아이와 나의 바다", singer = "아이유 (IU)", second = 0, playTime = 316, // 05:16
                isPlaying = false, music = "music_my_sea", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "그러나 시간이 지나도", lyrics2 = "아물지 않는 일들이 있지"
            )
        )
        songDao.insert(
            Song(
                title = "어푸 (Ah puh)", singer = "아이유 (IU)", second = 0, playTime = 200, // 03:20
                isPlaying = false, music = "music_ah_puh", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "I'm such a good surfer", lyrics2 = "가라앉지 않기"
            )
        )
        songDao.insert(
            Song(
                title = "에필로그", singer = "아이유 (IU)", second = 0, playTime = 229, // 03:49
                isPlaying = false, music = "music_epilogue", coverImg = R.drawable.img_album_exp2, isLike = false,
                lyrics1 = "나를 알게 되어서 기뻤는지", lyrics2 = "나를 사랑해서 좋았었는지"
            )
        )

        // --- 앨범 2: Next Level (aespa) ---
        songDao.insert(
            Song(
                title = "Next Level", singer = "aespa", second = 0, playTime = 221, // 03:41
                isPlaying = false, music = "music_next_level", coverImg = R.drawable.img_album_exp3, isLike = false,
                lyrics1 = "I'm on the Next Level Yeah", lyrics2 = "절대적 룰을 지켜"
            )
        )

        // --- 앨범 3: PERSONA (방탄소년단 (BTS)) ---
        songDao.insert(
            Song(
                title = "Intro : Persona", singer = "방탄소년단 (BTS)", second = 0, playTime = 171, // 02:51
                isPlaying = false, music = "music_persona_intro", coverImg = R.drawable.img_album_exp4, isLike = false,
                lyrics1 = "나는 누구인가 평생 물어온 질문", lyrics2 = "아마 평생 정답은 찾지 못할 그 질문"
            )
        )
        songDao.insert(
            Song(
                title = "작은 것들을 위한 시 (Boy With Luv)", singer = "방탄소년단 (BTS)", second = 0, playTime = 229, // 03:49
                isPlaying = false, music = "music_boy_with_luv", coverImg = R.drawable.img_album_exp4, isLike = false,
                lyrics1 = "모든 게 궁금해 How's your day", lyrics2 = "Oh tell me"
            )
        )
        songDao.insert(
            Song(
                title = "소우주 (Mikrokosmos)", singer = "방탄소년단 (BTS)", second = 0, playTime = 224, // 03:44
                isPlaying = false, music = "music_mikrokosmos", coverImg = R.drawable.img_album_exp4, isLike = false,
                lyrics1 = "반짝이는 별빛들", lyrics2 = "깜빡이는 불 켜진 건물"
            )
        )
        songDao.insert(
            Song(
                title = "Make It Right", singer = "방탄소년단 (BTS)", second = 0, playTime = 226, // 03:46
                isPlaying = false, music = "music_make_it_right", coverImg = R.drawable.img_album_exp4, isLike = false,
                lyrics1 = "내가 날 눈치챘던 순간", lyrics2 = "떠나야만 했어"
            )
        )
        songDao.insert(
            Song(
                title = "HOME", singer = "방탄소년단 (BTS)", second = 0, playTime = 234, // 03:54
                isPlaying = false, music = "music_home", coverImg = R.drawable.img_album_exp4, isLike = false,
                lyrics1 = "미칠듯한 설레임에", lyrics2 = "인사조차 못했어"
            )
        )
        songDao.insert(
            Song(
                title = "Jamais Vu", singer = "방탄소년단 (BTS)", second = 0, playTime = 227, // 03:47
                isPlaying = false, music = "music_jamais_vu", coverImg = R.drawable.img_album_exp4, isLike = false,
                lyrics1 = "또 져버린 것 같아", lyrics2 = "넌 화가 나 보여"
            )
        )
        songDao.insert(
            Song(
                title = "Dionysus", singer = "방탄소년단 (BTS)", second = 0, playTime = 249, // 04:09
                isPlaying = false, music = "music_dionysus", coverImg = R.drawable.img_album_exp4, isLike = false,
                lyrics1 = "쭉 들이켜", lyrics2 = "술잔 (Sippin') 팔짱 (Tippin')"
            )
        )

        // --- 앨범 4: GREAT! (모모랜드(MOMOLAND)) ---
        songDao.insert(
            Song(
                title = "뿜뿜", singer = "모모랜드(MOMOLAND)", second = 0, playTime = 208, // 03:28
                isPlaying = false, music = "music_bbumbbum", coverImg = R.drawable.img_album_exp5, isLike = false,
                lyrics1 = "설레어 너와 나의 랑데뷰 (랑데뷰)", lyrics2 = "내 마음을 들었다 놨다 해 맘대루 (맘대루)"
            )
        )
        songDao.insert(
            Song(
                title = "궁금해", singer = "모모랜드(MOMOLAND)", second = 0, playTime = 196, // 03:16
                isPlaying = false, music = "music_curious", coverImg = R.drawable.img_album_exp5, isLike = false,
                lyrics1 = "널 보면 설레는 이유", lyrics2 = "너 땜에 없던 버릇이 하나 생겼어"
            )
        )
        songDao.insert(
            Song(
                title = "Same Same", singer = "모모랜드(MOMOLAND)", second = 0, playTime = 198, // 03:18
                isPlaying = false, music = "music_same_same", coverImg = R.drawable.img_album_exp5, isLike = false,
                lyrics1 = "딱 너만큼만", lyrics2 = "딱 나만큼만"
            )
        )
        songDao.insert(
            Song(
                title = "Fly", singer = "모모랜드(MOMOLAND)", second = 0, playTime = 185, // 03:05
                isPlaying = false, music = "music_fly", coverImg = R.drawable.img_album_exp5, isLike = false,
                lyrics1 = "한걸음 다가와 속삭여 줄래", lyrics2 = "항상 널 비추는 빛이 되줄게 aye"
            )
        )
        songDao.insert(
            Song(
                title = "뿜뿜 (inst.)", singer = "모모랜드(MOMOLAND)", second = 0, playTime = 208, // 03:28
                isPlaying = false, music = "music_bbumbbum_inst", coverImg = R.drawable.img_album_exp5, isLike = false,
                lyrics1 = "", lyrics2 = ""
            )
        )
        songDao.insert(
            Song(
                title = "어마어마해 (EDM ver.) (inst.)", singer = "모모랜드(MOMOLAND)", second = 0, playTime = 203, // 03:23
                isPlaying = false, music = "music_amazing_inst", coverImg = R.drawable.img_album_exp5, isLike = false,
                lyrics1 = "", lyrics2 = ""
            )
        )

        // --- 앨범 5: Weekend (태연 (TAEYEON)) ---
        songDao.insert(
            Song(
                title = "Weekend", singer = "태연 (TAEYEON)", second = 0, playTime = 233, // 03:53
                isPlaying = false, music = "music_weekend", coverImg = R.drawable.img_album_exp6, isLike = false,
                lyrics1 = "가장 가까운 바다", lyrics2 = "혼자만의 영화관"
            )
        )
    }

    private fun inputDummyAlbums() {
        val songDB = SongDatabase.getInstance(this)!!
        val albumDao = songDB.albumDao()
        val albums = albumDao.getAlbums()

        if (albums.isNotEmpty()) return

        // Album(id: Int, title: String?, singer: String?, composer: String?, info: String?, coverImg: Int?)

        // 앨범 0: Butter
        albumDao.insert(
            Album(
                id = 0,
                title = "Butter",
                singer = "방탄소년단 (BTS)",
                composer = "Jenna Andrews and others",
                info = "2021.05.21 | 싱글 | 댄스 팝",
                coverImg = R.drawable.img_album_exp
            )
        )

        // 앨범 1: LILAC
        albumDao.insert(
            Album(
                id = 1,
                title = "LILAC",
                singer = "아이유 (IU)",
                composer = "imsuho and others",
                info = "2021.03.25 | 정규 | 댄스 팝",
                coverImg = R.drawable.img_album_exp2
            )
        )

        // 앨범 2: Next Level
        albumDao.insert(
            Album(
                id = 2,
                title = "Next Level",
                singer = "aespa",
                composer = "Mario Marchett and others",
                info = "2021.05.17 | 싱글 | 댄스 팝",
                coverImg = R.drawable.img_album_exp3
            )
        )

        // 앨범 3: PERSONA
        albumDao.insert(
            Album(
                id = 3,
                title = "PERSONA",
                singer = "방탄소년단 (BTS)",
                composer = "Pdogg and others",
                info = "2019.04.12 | 미니 | 알앤비 힙합",
                coverImg = R.drawable.img_album_exp4
            )
        )

        // 앨범 4: GREAT!
        albumDao.insert(
            Album(
                id = 4,
                title = "GREAT!",
                singer = "모모랜드(MOMOLAND)",
                composer = "신사동호랭이 and others",
                info = "2018.01.03 | 미니 | 댄스 팝",
                coverImg = R.drawable.img_album_exp5
            )
        )

        // 앨범 5: Weekend
        albumDao.insert(
            Album(
                id = 5,
                title = "Weekend",
                singer = "태연 (TAEYEON)",
                composer = "ROSEINPEACE and others",
                info = "2021.07.06 | 싱글 | 댄스 팝",
                coverImg = R.drawable.img_album_exp6
            )
        )
    }


}