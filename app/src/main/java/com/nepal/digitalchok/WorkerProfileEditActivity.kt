package com.nepal.digitalchok

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream

class WorkerProfileEditActivity : AppCompatActivity() {

    private lateinit var ivProfilePicture: ImageView
    private lateinit var etName: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etLocation: TextInputEditText
    private lateinit var chipGroupSkills: ChipGroup
    private lateinit var etExperience: TextInputEditText
    private lateinit var etHourlyRate: TextInputEditText
    private lateinit var etAbout: TextInputEditText
    private lateinit var btnSave: MaterialButton

    private var profilePicturePath: String? = null
    private var existingProfile: WorkerProfile? = null

    private val skillChipIds = mapOf(
        R.id.chipPlumber to "Plumber",
        R.id.chipElectrician to "Electrician",
        R.id.chipCarpenter to "Carpenter",
        R.id.chipPainter to "Painter",
        R.id.chipMason to "Mason",
        R.id.chipCleaner to "Cleaner",
        R.id.chipCook to "Cook",
        R.id.chipDriver to "Driver",
        R.id.chipTailor to "Tailor",
        R.id.chipMechanic to "Mechanic",
        R.id.chipGardener to "Gardener",
        R.id.chipHelper to "Helper"
    )

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { handleImageSelection(it) }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let { handleCameraImage(it) }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            takePictureLauncher.launch(null)
        } else {
            Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val lang = SettingsActivity.getSavedLanguage(newBase)
        SettingsActivity.setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_profile_edit)

        initViews()
        setupToolbar()
        setupProfilePicture()
        loadExistingProfile()
        setupSaveButton()
    }

    private fun initViews() {
        ivProfilePicture = findViewById(R.id.ivProfilePicture)
        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        etLocation = findViewById(R.id.etLocation)
        chipGroupSkills = findViewById(R.id.chipGroupSkills)
        etExperience = findViewById(R.id.etExperience)
        etHourlyRate = findViewById(R.id.etHourlyRate)
        etAbout = findViewById(R.id.etAbout)
        btnSave = findViewById(R.id.btnSave)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupProfilePicture() {
        findViewById<MaterialCardView>(R.id.cardProfilePicture).setOnClickListener {
            showImagePickerDialog()
        }
    }

    private fun showImagePickerDialog() {
        val options = arrayOf(
            getString(R.string.take_photo),
            getString(R.string.choose_from_gallery)
        )

        AlertDialog.Builder(this)
            .setTitle(R.string.add_photo)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndTakePhoto()
                    1 -> pickImageLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun checkCameraPermissionAndTakePhoto() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                takePictureLauncher.launch(null)
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun handleImageSelection(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            // Save bitmap to app storage
            saveBitmapToStorage(bitmap)
            
            // Display image
            ivProfilePicture.setImageBitmap(bitmap)
            ivProfilePicture.setPadding(0, 0, 0, 0)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_loading_image, Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleCameraImage(bitmap: Bitmap) {
        saveBitmapToStorage(bitmap)
        ivProfilePicture.setImageBitmap(bitmap)
        ivProfilePicture.setPadding(0, 0, 0, 0)
    }

    private fun saveBitmapToStorage(bitmap: Bitmap) {
        try {
            val file = File(filesDir, "profile_picture.jpg")
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.close()
            profilePicturePath = file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadExistingProfile() {
        existingProfile = ProfileManager.getProfile(this)
        
        existingProfile?.let { profile ->
            etName.setText(profile.name)
            etPhone.setText(profile.phone ?: "")
            etLocation.setText(profile.location)
            
            // Set selected skills
            profile.skills.forEach { skill ->
                skillChipIds.entries.find { it.value.equals(skill, ignoreCase = true) }?.let { entry ->
                    findViewById<Chip>(entry.key)?.isChecked = true
                }
            }
            
            if (profile.experience > 0) {
                etExperience.setText(profile.experience.toString())
            }
            if (profile.hourlyRate > 0) {
                etHourlyRate.setText(profile.hourlyRate.toString())
            }
            etAbout.setText(profile.about)
            
            // Load profile picture
            profile.profilePicturePath?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(path)
                    ivProfilePicture.setImageBitmap(bitmap)
                    ivProfilePicture.setPadding(0, 0, 0, 0)
                    profilePicturePath = path
                }
            }
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            saveProfile()
        }
    }

    private fun getSelectedSkills(): List<String> {
        val selectedSkills = mutableListOf<String>()
        skillChipIds.forEach { (chipId, skillName) ->
            val chip = findViewById<Chip>(chipId)
            if (chip.isChecked) {
                selectedSkills.add(skillName)
            }
        }
        return selectedSkills
    }

    private fun saveProfile() {
        val name = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val skills = getSelectedSkills()
        val experience = etExperience.text.toString().toIntOrNull() ?: 0
        val hourlyRate = etHourlyRate.text.toString().toIntOrNull() ?: 0
        val about = etAbout.text.toString().trim()

        // Validation
        if (name.isEmpty()) {
            etName.error = getString(R.string.enter_your_name)
            return
        }

        if (skills.isEmpty()) {
            Toast.makeText(this, R.string.select_at_least_one_skill, Toast.LENGTH_SHORT).show()
            return
        }

        // Create profile using factory method for proper skills handling
        val profile = WorkerProfile.create(
            id = existingProfile?.id ?: java.util.UUID.randomUUID().toString(),
            name = name,
            skill = skills.first(), // Primary skill
            skills = skills,
            location = location,
            phone = phone.ifEmpty { null },
            experience = experience,
            hourlyRate = hourlyRate,
            about = about,
            profilePicturePath = profilePicturePath,
            rating = existingProfile?.rating ?: 0f,
            isVerified = existingProfile?.isVerified ?: false,
            isAvailable = existingProfile?.isAvailable ?: true
        )

        // Save profile
        ProfileManager.saveProfile(this, profile)

        Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show()
        
        // Go back to dashboard
        finish()
    }
}

