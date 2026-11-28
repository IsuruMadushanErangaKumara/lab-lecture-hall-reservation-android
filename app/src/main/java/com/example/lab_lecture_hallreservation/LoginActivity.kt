package com.example.lab_lecture_hallreservation

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.lab_lecture_hallreservation.data.ReservationDbHelper
import com.example.lab_lecture_hallreservation.databinding.ActivityLoginBinding
import com.example.lab_lecture_hallreservation.databinding.DialogForgotPasswordBinding
import com.example.lab_lecture_hallreservation.util.SessionManager
import com.example.lab_lecture_hallreservation.util.ValidationUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Screen 2: Login Screen with SQLite credential verification, Remember Me, and Forgot Password reset.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: ReservationDbHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.loginRoot) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = ReservationDbHelper(this)
        sessionManager = SessionManager(this)

        prefillRememberedUser()
        setupListeners()
    }

    private fun prefillRememberedUser() {
        val prefilledUserId = intent.getStringExtra(EXTRA_USER_ID)
        when {
            !prefilledUserId.isNullOrBlank() -> {
                binding.etUserId.setText(prefilledUserId)
            }
            sessionManager.isRememberMeEnabled() && sessionManager.getSavedUserId().isNotBlank() -> {
                binding.etUserId.setText(sessionManager.getSavedUserId())
                binding.cbRememberMe.isChecked = true
            }
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.etUserId.doAfterTextChanged {
            binding.tilUserId.error = null
            binding.tvLoginError.visibility = View.GONE
        }

        binding.etPassword.doAfterTextChanged {
            binding.tilPassword.error = null
            binding.tvLoginError.visibility = View.GONE
        }

        binding.btnSignIn.setOnClickListener {
            attemptLogin()
        }

        binding.btnForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }

        binding.btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val userId = binding.etUserId.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        val userIdError = ValidationUtils.validateUserId(userId)
        val passwordError = if (password.isEmpty()) "Password is required" else null

        binding.tilUserId.error = userIdError
        binding.tilPassword.error = passwordError

        if (userIdError != null || passwordError != null) {
            return
        }

        try {
            val user = dbHelper.authenticateUser(userId, password)
            if (user == null) {
                binding.tvLoginError.text = "Invalid User ID or Password. Please try again."
                binding.tvLoginError.visibility = View.VISIBLE
                return
            }

            sessionManager.saveLoginSession(
                userId = user.userId,
                fullName = user.fullName,
                email = user.email,
                rememberMe = binding.cbRememberMe.isChecked
            )

            val intent = Intent(this, DashboardActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            binding.tvLoginError.text = "Database error while signing in. Please try again."
            binding.tvLoginError.visibility = View.VISIBLE
        }
    }

    private fun showForgotPasswordDialog() {
        val dialogBinding = DialogForgotPasswordBinding.inflate(layoutInflater)
        val currentUserId = binding.etUserId.text?.toString()?.trim().orEmpty()
        if (currentUserId.isNotEmpty()) {
            dialogBinding.etResetUserId.setText(currentUserId)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Reset Password")
            .setView(dialogBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Update Password", null)
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val resetUserId = dialogBinding.etResetUserId.text?.toString()?.trim().orEmpty()
                val resetEmail = dialogBinding.etResetEmail.text?.toString()?.trim().orEmpty()
                val newPass = dialogBinding.etResetNewPassword.text?.toString().orEmpty()
                val confirmPass = dialogBinding.etResetConfirmPassword.text?.toString().orEmpty()

                val idErr = ValidationUtils.validateUserId(resetUserId)
                val emailErr = ValidationUtils.validateEmail(resetEmail)
                val passErr = ValidationUtils.validatePassword(newPass)
                val confirmErr = ValidationUtils.validateConfirmPassword(newPass, confirmPass)

                dialogBinding.tilResetUserId.error = idErr
                dialogBinding.tilResetEmail.error = emailErr
                dialogBinding.tilResetNewPassword.error = passErr
                dialogBinding.tilResetConfirmPassword.error = confirmErr
                dialogBinding.tvResetError.visibility = View.GONE

                if (idErr != null || emailErr != null || passErr != null || confirmErr != null) {
                    return@setOnClickListener
                }

                try {
                    val updated = dbHelper.resetPassword(resetUserId, resetEmail, newPass)
                    if (!updated) {
                        dialogBinding.tvResetError.text =
                            "No registered account matches that User ID and Email."
                        dialogBinding.tvResetError.visibility = View.VISIBLE
                        return@setOnClickListener
                    }

                    binding.etUserId.setText(resetUserId.uppercase())
                    binding.etPassword.setText("")
                    dialog.dismiss()
                    Toast.makeText(
                        this,
                        "Password updated successfully. You can now sign in.",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (e: Exception) {
                    dialogBinding.tvResetError.text = "Unable to update password. Please try again."
                    dialogBinding.tvResetError.visibility = View.VISIBLE
                }
            }
        }

        dialog.show()
    }

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
    }
}
