package com.sap.codelab.view.detail

import androidx.lifecycle.SavedStateHandle
import com.sap.codelab.model.Memo
import com.sap.codelab.repository.IMemoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MemoDetailViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: IMemoRepository
    private lateinit var savedState: SavedStateHandle
    private lateinit var viewModel: MemoDetailViewModel

    private val testMemo = Memo(
        id = 1L,
        title = "Test",
        description = "Desc",
        reminderDate = 0L,
        reminderLatitude = 48.0,
        reminderLongitude = 11.0
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        repository = mockk(relaxed = true)
        savedState = SavedStateHandle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadMemo sets memo state from repository`() = runTest {
        coEvery { repository.getMemoById(1L) } returns testMemo
        viewModel = MemoDetailViewModel(repository, savedState, CoroutineScope(testDispatcher))

        viewModel.loadMemo(1L)
        advanceUntilIdle()

        assertEquals(testMemo, viewModel.memo.value)
    }

    @Test
    fun `default location state before updateLocation`() {
        viewModel = MemoDetailViewModel(repository, savedState, CoroutineScope(testDispatcher))
        assertFalse(viewModel.locationSelected)
        assertEquals(0.0, viewModel.selectedLatitude, 0.0)
        assertEquals(0.0, viewModel.selectedLongitude, 0.0)
    }

    @Test
    fun `updateLocation stores lat and lng in saved state`() {
        viewModel = MemoDetailViewModel(repository, savedState, CoroutineScope(testDispatcher))

        viewModel.updateLocation(48.123, 11.456)

        assertEquals(48.123, viewModel.selectedLatitude, 0.0)
        assertEquals(11.456, viewModel.selectedLongitude, 0.0)
        assertTrue(viewModel.locationSelected)
    }

    @Test
    fun `save without location emits ValidationError with locationMissing`() {
        viewModel = MemoDetailViewModel(repository, savedState, CoroutineScope(testDispatcher))

        viewModel.save(title = "Title", description = "Desc")

        val result = viewModel.saveResult.value
        assertTrue(result is MemoDetailViewModel.SaveResult.ValidationError)
        val error = result as MemoDetailViewModel.SaveResult.ValidationError
        assertFalse(error.titleEmpty)
        assertFalse(error.descriptionEmpty)
        assertTrue(error.locationMissing)
    }

    @Test
    fun `save with all blank fields and no location emits all errors`() {
        viewModel = MemoDetailViewModel(repository, savedState, CoroutineScope(testDispatcher))

        viewModel.save(title = "", description = "")

        val result = viewModel.saveResult.value
        assertTrue(result is MemoDetailViewModel.SaveResult.ValidationError)
        val error = result as MemoDetailViewModel.SaveResult.ValidationError
        assertTrue(error.titleEmpty)
        assertTrue(error.descriptionEmpty)
        assertTrue(error.locationMissing)
    }

    @Test
    fun `save with valid input calls repository and emits Success`() = runTest {
        val memoSlot = slot<Memo>()
        coEvery { repository.saveMemo(capture(memoSlot)) } returns Unit
        viewModel = MemoDetailViewModel(repository, savedState, CoroutineScope(testDispatcher))
        viewModel.updateLocation(48.123, 11.456)

        viewModel.save(title = "My Title", description = "My Desc")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.saveMemo(any()) }
        val saved = memoSlot.captured
        assertEquals("My Title", saved.title)
        assertEquals("My Desc", saved.description)
        assertEquals(48.123, saved.reminderLatitude, 0.0)
        assertEquals(11.456, saved.reminderLongitude, 0.0)
        assertEquals(0L, saved.id)
        assertFalse(saved.isDone)

        assertEquals(MemoDetailViewModel.SaveResult.Success, viewModel.saveResult.value)
    }
}
