package com.example.flo.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flo.SongDatabase
import com.example.flo.model.User
import com.example.flo.databinding.ActivitySignupBinding

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userDB = SongDatabase.getInstance(this)!!

        binding.signupCompleteBtn.setOnClickListener {
            val emailId = binding.signupEmailIdEt.text.toString()
            val emailDomain = binding.signupEmailDomainEt.text.toString()
            val email = "$emailId@$emailDomain"
            val name = "" // XML has no name field
            val password = binding.signupPwEt.text.toString()
            val confirm = binding.signupPwCheckEt.text.toString()

            if (emailId.isEmpty() || emailDomain.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirm) {
                Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val existingUser = userDB.userDao().getUserByEmail(email)
            if (existingUser != null) {
                Toast.makeText(this, "이미 존재하는 이메일입니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            userDB.userDao().insert(User(email, password, name))
            Toast.makeText(this, "회원가입 성공! 로그인 해주세요.", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}