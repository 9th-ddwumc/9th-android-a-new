package com.example.flo.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import com.example.flo.databinding.ActivityLoginBinding
import com.example.flo.SongDatabase

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var songDB: SongDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // DB 초기화
        songDB = Room.databaseBuilder(
            this,
            SongDatabase::class.java,
            "song-database"
        ).allowMainThreadQueries().build()

        // 회원가입 이동
        binding.loginSignupTv.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        // 로그인 버튼
        binding.loginBtn.setOnClickListener {
            login()
        }
    }

    private fun login() {
        val emailId = binding.loginEmailIdEt.text.toString()
        val emailDomain = binding.loginEmailDomainEt.text.toString()
        val password = binding.loginPwEt.text.toString()

        if (emailId.isEmpty() || emailDomain.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val email = "$emailId@$emailDomain"

        // DB에서 user 조회
        val user = songDB.userDao().getUser(email, password)

        if (user != null) {
            saveUserId(user.id)
            Toast.makeText(this, "${user.email}님 환영합니다!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()

        } else {
            Toast.makeText(this, "이메일 또는 비밀번호가 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveUserId(userId: Int) {
        val spf = getSharedPreferences("auth", MODE_PRIVATE)
        val editor = spf.edit()
        editor.putInt("userId", userId)
        editor.apply()
    }
}