package com.example.flo.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flo.network.NetworkManager
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.flo.SongDatabase
import com.example.flo.databinding.ActivityLoginBinding
import com.example.flo.network.AuthRepository
import com.example.flo.network.dto.LoginRequest
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var songDB: SongDatabase
    private lateinit var authRepository: AuthRepository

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

        authRepository = AuthRepository()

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
        val request = LoginRequest(email, password)

        lifecycleScope.launch {
            val result = authRepository.login(request)

            result.onSuccess { loginData ->
                Toast.makeText(this@LoginActivity, "${loginData.name}님 환영합니다!", Toast.LENGTH_SHORT).show()

                saveUserId(loginData.memberId)

                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            }.onFailure {
                Toast.makeText(this@LoginActivity, "로그인 실패: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveUserId(userId: Int) {
        val spf = getSharedPreferences("auth", MODE_PRIVATE)
        val editor = spf.edit()
        editor.putInt("userId", userId)
        editor.apply()
    }
}