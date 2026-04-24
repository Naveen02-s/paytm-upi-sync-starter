package com.example.paytmupisync.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.paytmupisync.PaytmUpiSyncApp
import com.example.paytmupisync.databinding.ActivityAuthBinding
import com.example.paytmupisync.ui.dashboard.DashboardActivity

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding

    private val viewModel: AuthViewModel by viewModels {
        val container = (application as PaytmUpiSyncApp).appContainer
        AuthViewModelFactory(container.authRepository)
    }

    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (viewModel.hasSession()) {
            openDashboard()
            return
        }

        binding.submitButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (email.isBlank() || password.isBlank() || (!isLoginMode && name.isBlank())) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isLoginMode) {
                viewModel.login(email, password)
            } else {
                viewModel.signup(name, email, password)
            }
        }

        binding.toggleModeText.setOnClickListener {
            isLoginMode = !isLoginMode
            renderMode()
        }

        viewModel.state.observe(this) { state ->
            when (state) {
                AuthUiState.Idle -> Unit
                AuthUiState.Loading -> binding.submitButton.isEnabled = false
                AuthUiState.Success -> openDashboard()
                is AuthUiState.Error -> {
                    binding.submitButton.isEnabled = true
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        renderMode()
    }

    private fun renderMode() {
        binding.nameLayout.visibility = if (isLoginMode) android.view.View.GONE else android.view.View.VISIBLE
        binding.headingText.text = if (isLoginMode) "Login" else "Create account"
        binding.submitButton.text = if (isLoginMode) "Login" else "Sign up"
        binding.toggleModeText.text = if (isLoginMode) "Need an account? Sign up" else "Already registered? Login"
        binding.submitButton.isEnabled = true
    }

    private fun openDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}

