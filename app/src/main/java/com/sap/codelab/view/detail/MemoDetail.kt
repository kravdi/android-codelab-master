package com.sap.codelab.view.detail

import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.sap.codelab.R
import com.sap.codelab.databinding.ActivityMemoDetailBinding
import com.sap.codelab.model.Memo
import com.sap.codelab.view.map.MapProvider
import kotlinx.coroutines.launch
import org.koin.android.scope.AndroidScopeComponent
import org.koin.androidx.scope.activityScope
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.scope.Scope

internal const val BUNDLE_MEMO_ID: String = "memoId"

internal class MemoDetail : AppCompatActivity(), AndroidScopeComponent {

    override val scope: Scope by activityScope()
    private lateinit var binding: ActivityMemoDetailBinding
    private val model: MemoDetailViewModel by viewModel()
    private val mapProvider: MapProvider by scope.inject()
    private var isViewMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMemoDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val memoId = intent.getLongExtra(BUNDLE_MEMO_ID, -1)
        isViewMode = memoId != -1L

        val mapView = mapProvider.createMapView(this)
        binding.contentMemoForm.mapContainer.addView(mapView)
        mapProvider.enableMyLocation()

        if (isViewMode) {
            setupViewMode(memoId, savedInstanceState)
        } else {
            setupCreateMode()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.saveResult.collect { result ->
                    result?.let { handleSaveResult(it) }
                }
            }
        }
    }

    private fun setupViewMode(memoId: Long, savedInstanceState: Bundle?) {
        mapProvider.setReadOnly(true)
        binding.contentMemoForm.run {
            memoTitle.isEnabled = false
            memoDescription.isEnabled = false
            selectLocationLabel.text = getString(R.string.location_label)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.memo.collect { value ->
                    value?.let { memo -> showMemo(memo) }
                }
            }
        }

        if (savedInstanceState == null) {
            model.loadMemo(memoId)
        }
    }

    private fun showMemo(memo: Memo) {
        binding.contentMemoForm.run {
            memoTitle.setText(memo.title)
            memoDescription.setText(memo.description)
        }
        mapProvider.setInitialCenter(memo.reminderLatitude, memo.reminderLongitude, 15.0)
        mapProvider.showMarker(memo.reminderLatitude, memo.reminderLongitude)
    }

    private fun setupCreateMode() {
        mapProvider.setOnLocationSelectedListener { lat, lng ->
            Log.d("MemoDetail", "Selected location: $lat, $lng")
            model.updateLocation(lat, lng)
            binding.contentMemoForm.locationError.visibility = View.GONE
        }
        if (model.locationSelected) {
            mapProvider.setInitialCenter(model.selectedLatitude, model.selectedLongitude, 15.0)
            mapProvider.showMarker(model.selectedLatitude, model.selectedLongitude)
        } else {
            binding.contentMemoForm.mapContainer.post { mapProvider.zoomToMyLocation() }
        }
    }

    override fun onResume() {
        super.onResume()
        mapProvider.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapProvider.onPause()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (!isViewMode) {
            menuInflater.inflate(R.menu.menu_create_memo, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_save -> {
                saveMemo()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveMemo() {
        binding.contentMemoForm.run {
            model.save(memoTitle.text.toString(), memoDescription.text.toString())
        }
    }

    private fun handleSaveResult(result: MemoDetailViewModel.SaveResult) {
        when (result) {
            is MemoDetailViewModel.SaveResult.Success -> {
                setResult(RESULT_OK)
                finish()
            }
            is MemoDetailViewModel.SaveResult.ValidationError -> {
                binding.contentMemoForm.run {
                    memoTitleContainer.error = if (result.titleEmpty) getString(R.string.memo_title_empty_error) else null
                    memoDescriptionContainer.error = if (result.descriptionEmpty) getString(R.string.memo_text_empty_error) else null
                    if (result.locationMissing) {
                        locationError.text = getString(R.string.memo_location_empty_error)
                        locationError.visibility = View.VISIBLE
                    } else {
                        locationError.visibility = View.GONE
                    }
                }
            }
        }
    }
}
