package com.sap.codelab.view.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.sap.codelab.R
import com.sap.codelab.databinding.ActivityHomeBinding
import com.sap.codelab.service.StartLocationTrackingUseCase
import com.sap.codelab.view.detail.BUNDLE_MEMO_ID
import com.sap.codelab.view.detail.MemoDetail
import com.sap.codelab.voice.VoiceCommand
import com.sap.codelab.voice.SpeechInputProvider
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * The main activity of the app. Shows a list of recorded memos and lets the user add new memos.
 */
internal class Home : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val model: HomeViewModel by viewModel()
    private val startLocationTracking: StartLocationTrackingUseCase by inject()
    private val speechInputProvider: SpeechInputProvider by inject()

    private val notificationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) ensurePermissionsAndStart()
    }

    private val locationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        if (results.any { it.value }) ensurePermissionsAndStart()
    }

    private val backgroundLocationLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) ensurePermissionsAndStart()
    }

    private val audioPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoiceRecognition()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        // Setup the adapter and the recycler view
        val adapter = initializeAdapter()
        setupRecyclerView(adapter)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.memos.collect { memos ->
                    adapter.submitList(memos)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.showAll.collect {
                    invalidateOptionsMenu()
                }
            }
        }

        binding.fab.setOnClickListener {
            // Handles clicks on the FAB button > creates a new Memo
            startActivity(Intent(this@Home, MemoDetail::class.java))
        }

        ensurePermissionsAndStart()
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun ensurePermissionsAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }

        if (!startLocationTracking.hasLocationPermission(this)) {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            return
        }

        startLocationTracking(this)
    }

    /**
     * Initializes the adapter and sets the needed callbacks.
     */
    private fun initializeAdapter(): MemoAdapter {
        return MemoAdapter({ memo ->
            // Implementation for when the user selects a row to show the detail view
            showMemo(memo.id)
        }, { memo, isChecked ->
            // Implementation for when the user marks a memo as completed
            model.updateMemo(memo, isChecked)
        })
    }

    /**
     * Opens the Memo detail view for the given memoId.
     *
     * @param memoId    - the id of the memo to be shown.
     */
    private fun showMemo(memoId: Long) {
        val intent = Intent(this@Home, MemoDetail::class.java)
        intent.putExtra(BUNDLE_MEMO_ID, memoId)
        startActivity(intent)
    }

    /**
     * Initializes the recycler view to display the list of memos.
     */
    private fun setupRecyclerView(adapter: MemoAdapter) {
        binding.contentHome.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@Home, LinearLayoutManager.VERTICAL, false)
            this.adapter = adapter
            addItemDecoration(DividerItemDecoration(this@Home, (layoutManager as LinearLayoutManager).orientation))
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val showAll = model.showAll.value
        menu.findItem(R.id.action_show_all)?.isVisible = !showAll
        menu.findItem(R.id.action_show_open)?.isVisible = showAll
        return super.onPrepareOptionsMenu(menu)
    }

    /**
     * Handles actionbar interactions.
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_voice -> {
                startVoiceRecognition()
                true
            }
            R.id.action_show_all -> {
                model.loadAllMemos()
                true
            }
            R.id.action_show_open -> {
                model.loadOpenMemos()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private var listeningSnackbar: Snackbar? = null

    private fun startVoiceRecognition() {
        if (!hasPermission(Manifest.permission.RECORD_AUDIO)) {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        if (!speechInputProvider.isAvailable()) {
            showSnackbar(getString(R.string.voice_not_available))
            return
        }
        speechInputProvider.startListening(
            onListening = {
                listeningSnackbar = Snackbar.make(binding.root, R.string.voice_listening, Snackbar.LENGTH_INDEFINITE)
                listeningSnackbar?.show()
            },
            onResult = ::handleVoiceCommand,
            onError = {
                updateListeningSnackbar(getString(R.string.voice_no_speech))
            }
        )
    }

    private fun handleVoiceCommand(command: VoiceCommand) {
        if (command is VoiceCommand.Unknown) {
            updateListeningSnackbar(getString(R.string.voice_not_recognized, command.rawText))
            return
        }
        dismissListeningSnackbar()
        when (command) {
            is VoiceCommand.CreateMemo -> startActivity(Intent(this, MemoDetail::class.java))
            is VoiceCommand.ShowAll -> model.loadAllMemos()
            is VoiceCommand.ShowOpen -> model.loadOpenMemos()
            else -> Unit
        }
    }

    private fun dismissListeningSnackbar() {
        listeningSnackbar?.dismiss()
        listeningSnackbar = null
    }

    private fun updateListeningSnackbar(message: String) {
        listeningSnackbar?.let {
            it.setText(message)
            it.duration = Snackbar.LENGTH_SHORT
            it.show()
        } ?: showSnackbar(message)
        listeningSnackbar = null
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}
