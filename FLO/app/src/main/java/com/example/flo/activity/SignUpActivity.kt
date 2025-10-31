package com.example.flo.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flo.databinding.ActivitySignupBinding

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.signupCompleteBtn.setOnClickListener {
            val email = "${binding.signupEmailIdEt.text}@${binding.signupEmailDomainEt.text}"
            val pw = binding.signupPwEt.text.toString()
            val pwCheck = binding.signupPwCheckEt.text.toString()

            if (pw != pwCheck) {
                Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "가입 완료: $email", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}