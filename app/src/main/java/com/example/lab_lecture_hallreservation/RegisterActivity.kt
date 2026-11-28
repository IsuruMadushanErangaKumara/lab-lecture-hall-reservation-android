package com.example.lab_lecture_hallreservation

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.lab_lecture_hallreservation.data.ReservationDbHelper
import com.example.lab_lecture_hallreservation.databinding.ActivityRegisterBinding
import com.example.lab_lecture_hallreservation.util.ValidationUtils
import java.util.Locale

/**
 * Screen 3: Register Screen for creating a new user account and saving it securely in SQLite.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: ReservationDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.registerRoot) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = ReservationDbHelper(this)
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.etFullName.doAfterTextChanged {
            binding.tilFullName.error = null
            binding.tvRegisterError.visibility = View.GONE
        }
        binding.etUserId.doAfterTextChanged {
            binding.tilUserId.error = null
            binding.tvRegisterError.visibility = View.GONE
        }
        binding.etEmail.doAfterTextChanged {
            binding.tilEmail.error = null
            binding.tvRegisterError.visibility = View.GONE
        }
        binding.etPassword.doAfterTextChanged {
            binding.tilPassword.error = null
            binding.tvRegisterError.visibility = View.GONE
        }
        binding.etConfirmPassword.doAfterTextChanged {
            binding.tilConfirmPassword.error = null
            binding.tvRegisterError.visibility = View.GONE
        }

        binding.btnCreateAccount.setOnClickListener {
            attemptRegister()
        }

        binding.btnGoToLogin.setOnClickListener {
            openLogin(null)
        }
    }

    private fun attemptRegister() {
        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val userId = binding.etUserId.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

        val nameErr = ValidationUtils.validateFullName(fullName)
        val idErr = ValidationUtils.validateUserId(userId)
        val emailErr = ValidationUtils.validateEmail(email)
        val passErr = ValidationUtils.validatePassword(password)
        val confirmErr = ValidationUtils.validateConfirmPassword(password, confirmPassword)

        binding.tilFullName.error = nameErr
        binding.tilUserId.error = idErr
        binding.tilEmail.error = emailErr
        binding.tilPassword.error = passErr
        binding.tilConfirmPassword.error = confirmErr
        binding.tvRegisterError.visibility = View.GONE

        if (nameErr != null || idErr != null || emailErr != null || passErr != null || confirmErr != null) {
            return
        }

        try {
            if (dbHelper.isUserIdExists(userId)) {
                binding.tilUserId.error = "This User ID is already registered"
                return
            }

            if (dbHelper.isEmailExists(email)) {
                binding.tilEmail.error = "This Email is already registered"
                return
            }

            val insertedId = dbHelper.registerUser(fullName, userId, email, password)
            if (insertedId == -1L) {
                binding.tvRegisterError.text = "Could not save your account. Please try again."
                binding.tvRegisterError.visibility = View.VISIBLE
                return
            }

            Toast.makeText(
                this,
                "Account created for ${userId.uppercase(Locale.getDefault())}! Please sign in.",
                Toast.LENGTH_LONG
            ).show()
            openLogin(userId.uppercase(Locale.getDefault()))
        } catch (e: Exception) {
            binding.tvRegisterError.text = "Database error while registering. Please try again."
            binding.tvRegisterError.visibility = View.VISIBLE
        }
    }

    private fun openLogin(prefilledUserId: String?) {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (!prefilledUserId.isNullOrBlank()) {
                putExtra(LoginActivity.EXTRA_USER_ID, prefilledUserId)
            }
        }
        startActivity(intent)
        finish()
    }
}
