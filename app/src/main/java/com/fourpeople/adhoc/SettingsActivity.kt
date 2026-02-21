package com.fourpeople.adhoc

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fourpeople.adhoc.databinding.ActivitySettingsBinding
import com.fourpeople.adhoc.service.PanicModeService

/**
 * Settings activity for configuring Panic Mode behavior.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadSettings()
    }

    private fun setupUI() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"

        binding.panicWarningTypeGroup.setOnCheckedChangeListener { _, checkedId ->
            val warningType = when (checkedId) {
                R.id.panicWarningVibration -> PanicModeService.WARNING_VIBRATION
                R.id.panicWarningSound -> PanicModeService.WARNING_SOUND
                R.id.panicWarningBoth -> PanicModeService.WARNING_BOTH
                else -> PanicModeService.WARNING_VIBRATION
            }
            savePanicWarningTypeSetting(warningType)
        }

        binding.panicAutoDataSwitch.setOnCheckedChangeListener { _, isChecked ->
            savePanicAutoDataSetting(isChecked)
        }
    }

    private fun loadSettings() {
        val panicPrefs = getSharedPreferences("panic_settings", Context.MODE_PRIVATE)
        val warningType = panicPrefs.getString(PanicModeService.PREF_GENTLE_WARNING_TYPE, PanicModeService.WARNING_VIBRATION)
        when (warningType) {
            PanicModeService.WARNING_VIBRATION -> binding.panicWarningVibration.isChecked = true
            PanicModeService.WARNING_SOUND -> binding.panicWarningSound.isChecked = true
            PanicModeService.WARNING_BOTH -> binding.panicWarningBoth.isChecked = true
        }
        binding.panicAutoDataSwitch.isChecked = panicPrefs.getBoolean(PanicModeService.PREF_AUTO_ACTIVATE_DATA, false)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun savePanicWarningTypeSetting(warningType: String) {
        val preferences = getSharedPreferences("panic_settings", Context.MODE_PRIVATE)
        preferences.edit().putString(PanicModeService.PREF_GENTLE_WARNING_TYPE, warningType).apply()
        val message = when (warningType) {
            PanicModeService.WARNING_VIBRATION -> "Gentle warning: vibration only"
            PanicModeService.WARNING_SOUND -> "Gentle warning: sound only"
            PanicModeService.WARNING_BOTH -> "Gentle warning: vibration and sound"
            else -> "Warning type updated"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun savePanicAutoDataSetting(enabled: Boolean) {
        val preferences = getSharedPreferences("panic_settings", Context.MODE_PRIVATE)
        preferences.edit().putBoolean(PanicModeService.PREF_AUTO_ACTIVATE_DATA, enabled).apply()
        Toast.makeText(this, if (enabled) "Auto-activate data enabled" else "Auto-activate data disabled", Toast.LENGTH_SHORT).show()
    }
}
