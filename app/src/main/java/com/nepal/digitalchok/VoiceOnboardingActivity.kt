package com.nepal.digitalchok

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextWatcher
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class VoiceOnboardingActivity : AppCompatActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var etSkill: TextInputEditText
    private lateinit var etLocation: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var btnSubmit: MaterialButton

    companion object {
        private const val REQUEST_CODE_NAME = 100
        private const val REQUEST_CODE_SKILL = 101
    }

    override fun attachBaseContext(newBase: android.content.Context) {
        val lang = SettingsActivity.getSavedLanguage(newBase)
        SettingsActivity.setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_voice_onboarding)

        initViews()
        setupToolbar()
        setupTextWatchers()
        setupVoiceButtons()
        setupSubmitButton()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etSkill = findViewById(R.id.etSkill)
        etLocation = findViewById(R.id.etLocation)
        etPhone = findViewById(R.id.etPhone)
        btnSubmit = findViewById(R.id.btnSubmit)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateSubmitButtonState()
            }
        }
        
        etName.addTextChangedListener(textWatcher)
        etSkill.addTextChangedListener(textWatcher)
    }

    private fun setupVoiceButtons() {
        findViewById<ImageButton>(R.id.btnRecordName).setOnClickListener {
            startVoiceInput(REQUEST_CODE_NAME)
        }

        findViewById<ImageButton>(R.id.btnRecordSkill).setOnClickListener {
            startVoiceInput(REQUEST_CODE_SKILL)
        }
    }

    private fun setupSubmitButton() {
        btnSubmit.setOnClickListener {
            saveProfile()
        }
    }

    private fun updateSubmitButtonState() {
        val nameValid = !etName.text.isNullOrBlank()
        val skillValid = !etSkill.text.isNullOrBlank()
        btnSubmit.isEnabled = nameValid && skillValid
    }

    private fun startVoiceInput(requestCode: Int) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            // Support both Nepali and English
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ne-NP")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ne-NP")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.listening))
        }
        
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(intent, requestCode)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.voice_not_supported, Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (resultCode == RESULT_OK && data != null) {
            val results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.firstOrNull() ?: return

            when (requestCode) {
                REQUEST_CODE_NAME -> {
                    etName.setText(spokenText)
                    etName.setSelection(spokenText.length)
                }
                REQUEST_CODE_SKILL -> {
                    etSkill.setText(spokenText)
                    etSkill.setSelection(spokenText.length)
                }
            }
            
            updateSubmitButtonState()
        }
    }

    private fun saveProfile() {
        val name = etName.text.toString().trim()
        val skill = etSkill.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val phone = etPhone.text.toString().trim()

        // Create worker profile
        val profile = WorkerProfile(
            name = name,
            skill = skill,
            location = location.ifEmpty { "" },
            phone = phone.ifEmpty { null }
        )
        
        // Save profile to storage
        ProfileManager.saveProfile(this, profile)
        android.util.Log.d("VoiceOnboarding", "Profile saved: $profile")

        Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show()
        
        // Navigate based on user role
        val userRole = RoleSelectionActivity.getUserRole(this)
        if (userRole == RoleSelectionActivity.ROLE_WORKER) {
            // Go back to worker dashboard
            startActivity(Intent(this, WorkerDashboardActivity::class.java))
        } else {
            // Go to worker list for customers
            startActivity(Intent(this, WorkerListActivity::class.java))
        }
        finish()
    }
}
