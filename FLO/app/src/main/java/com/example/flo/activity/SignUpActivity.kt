package com.example.flo.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.flo.databinding.ActivitySignupBinding
import com.example.flo.model.network.SignUpRequest
import com.example.flo.network.AuthRepository
import com.example.flo.network.AuthView
import com.example.flo.network.NetworkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity(), AuthView {

    private lateinit var binding: ActivitySignupBinding
    private val repository = AuthRepository(NetworkManager.authService)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.signupCompleteBtn.setOnClickListener {
            signUp()
        }
    }

    private fun signUp() {
        val emailId = binding.signupEmailIdEt.text.toString()
        val emailDomain = binding.signupEmailDomainEt.text.toString()
        val pw = binding.signupPwEt.text.toString()
        val pwCheck = binding.signupPwCheckEt.text.toString()
        val nickname = binding.signupNicknameEt.text.toString()

        //  빈칸 체크
        if (emailId.isEmpty() || emailDomain.isEmpty() || pw.isEmpty() || pwCheck.isEmpty()) {
            Toast.makeText(this, "모든 항목을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val email = "$emailId@$emailDomain"

        //  비밀번호 일치 여부
        if (pw != pwCheck) {
            Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = SignUpRequest(
            email = email,
            password = pw,
            nickname = nickname
        )

        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.signup(request)

            runOnUiThread {
                result.onSuccess {
                    onSignUpSuccess()
                }.onFailure {
                    onSignUpFailure(it.message ?: "회원가입 실패")
                }
            }
        }

    }

    override fun onSignUpSuccess() {
        Toast.makeText(this, "회원가입 성공! 로그인해주세요.", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onSignUpFailure(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onLoginSuccess(memberId: Int, accessToken: String, name: String) {}
    override fun onLoginFailure(message: String) {}

}