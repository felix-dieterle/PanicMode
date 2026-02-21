package com.fourpeople.adhoc

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.fourpeople.adhoc.databinding.ActivityMainBinding
import com.fourpeople.adhoc.service.PanicModeService
import com.fourpeople.adhoc.util.LogManager

/**
 * Main activity for the 4people app.
 * Allows users to activate Panic Mode with a single click.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isPanicModeActive = false

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val mandatoryPermissions = getMandatoryPermissions().filter {
            !shouldFilterBackgroundLocation(it)
        }
        val allMandatoryGranted = mandatoryPermissions.all { permission ->
            permissions[permission] == true
        }

        if (!allMandatoryGranted) {
            showPermissionDeniedDialog()
        }
    }

    private val requestBackgroundLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Background location requested; no pending action needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        LogManager.logInfo("MainActivity", "Application started")

        setupUI()

        // Request all permissions on startup to ensure they're available
        // for critical services (panic mode, etc.)
        requestPermissionsOnStartup()
    }

    override fun onResume() {
        super.onResume()

        // Check if panic mode service is actually running and update state
        isPanicModeActive = PanicModeService.isActive(this)
        updatePanicModeUI()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun setupUI() {
        binding.logButton.setOnClickListener {
            startActivity(Intent(this, LogWindowActivity::class.java))
        }

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.panicModeButton.setOnClickListener {
            togglePanicMode()
        }

        binding.panicHelpButton.setOnClickListener {
            showPanicModeHelp()
        }

        updatePanicModeUI()
    }

    private fun requestPermissionsOnStartup() {
        if (checkPermissions()) {
            return
        }
        requestPermissions()
    }

    private fun checkPermissions(): Boolean {
        val mandatoryPermissions = getMandatoryPermissions().filter {
            !shouldFilterBackgroundLocation(it)
        }

        val foregroundPermissionsGranted = mandatoryPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

        val backgroundLocationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            hasBackgroundLocationPermission()
        } else {
            true
        }

        return foregroundPermissionsGranted && backgroundLocationGranted
    }

    private fun hasBackgroundLocationPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    private fun shouldFilterBackgroundLocation(permission: String): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
               permission == Manifest.permission.ACCESS_BACKGROUND_LOCATION
    }

    private fun requestBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            AlertDialog.Builder(this)
                .setTitle(R.string.permission_required)
                .setMessage(R.string.background_location_explanation)
                .setPositiveButton(R.string.grant_permissions) { _, _ ->
                    requestBackgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    private fun requestPermissions() {
        val requiredPermissions = getRequiredPermissions().filter {
            !shouldFilterBackgroundLocation(it)
        }

        if (requiredPermissions.isNotEmpty() && shouldShowRequestPermissionRationale(requiredPermissions.first())) {
            showPermissionRationaleDialog()
        } else {
            requestPermissionsLauncher.launch(requiredPermissions.toTypedArray())
        }
    }

    private fun getRequiredPermissions(): List<String> {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.CHANGE_WIFI_STATE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
        } else {
            permissions.add(Manifest.permission.BLUETOOTH)
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }

        return permissions
    }

    private fun getMandatoryPermissions(): List<String> {
        return getRequiredPermissions().filter { permission ->
            permission != Manifest.permission.SEND_SMS
        }
    }

    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.permission_required)
            .setMessage(R.string.permission_detailed_explanation)
            .setPositiveButton(R.string.grant_permissions) { _, _ ->
                val requiredPermissions = getRequiredPermissions().filter {
                    !shouldFilterBackgroundLocation(it)
                }
                requestPermissionsLauncher.launch(requiredPermissions.toTypedArray())
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showPermissionDeniedDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.permission_required)
            .setMessage(R.string.permission_denied_message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun togglePanicMode() {
        if (!checkPermissions()) {
            AlertDialog.Builder(this)
                .setTitle(R.string.permission_required)
                .setMessage(R.string.panic_permission_message)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    requestPermissions()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
            return
        }

        val intent = Intent(this, PanicModeService::class.java)
        if (!isPanicModeActive) {
            AlertDialog.Builder(this)
                .setTitle(R.string.activate_panic)
                .setMessage("Activating panic mode will:\n\n" +
                        "• Request confirmation every 30 seconds\n" +
                        "• Alert with vibration if no confirmation\n" +
                        "• Escalate to full alarm if still no response\n" +
                        "• Notify emergency contacts if necessary\n\n" +
                        "Are you sure you want to activate panic mode?")
                .setPositiveButton(android.R.string.yes) { _, _ ->
                    isPanicModeActive = true
                    LogManager.logEvent("MainActivity", "Panic mode activated by user")
                    intent.action = PanicModeService.ACTION_START
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(intent)
                    } else {
                        startService(intent)
                    }
                    updatePanicModeUI()
                    Toast.makeText(this, R.string.panic_active, Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(android.R.string.no, null)
                .show()
        } else {
            isPanicModeActive = false
            LogManager.logEvent("MainActivity", "Panic mode deactivated by user")
            intent.action = PanicModeService.ACTION_STOP
            startService(intent)
            updatePanicModeUI()
            Toast.makeText(this, R.string.panic_inactive, Toast.LENGTH_SHORT).show()
        }
    }

    private fun updatePanicModeUI() {
        if (isPanicModeActive) {
            binding.panicModeButton.text = "🔴 ${getString(R.string.deactivate_panic)}"
            binding.panicModeButton.backgroundTintList =
                ContextCompat.getColorStateList(this, android.R.color.holo_orange_dark)
        } else {
            binding.panicModeButton.text = getString(R.string.activate_panic)
            binding.panicModeButton.backgroundTintList =
                ContextCompat.getColorStateList(this, android.R.color.holo_red_dark)
        }
    }

    private fun showPanicModeHelp() {
        val intent = Intent(this, HelpActivity::class.java)
        intent.putExtra(HelpActivity.EXTRA_INITIAL_TAB, HelpActivity.TAB_PANIC_MODE)
        startActivity(intent)
    }
}
