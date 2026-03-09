package com.sap.codelab.view.home

import com.sap.codelab.model.Memo
import com.sap.codelab.repository.IMemoRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: IMemoRepository
    private lateinit var viewModel: HomeViewModel

    private val openMemos = listOf(
        Memo(1L, "Open", "Desc", 0L, 48.0, 11.0, isDone = false)
    )
    private val allMemos = listOf(
        Memo(1L, "Open", "Desc", 0L, 48.0, 11.0, isDone = false),
        Memo(2L, "Done", "Desc", 0L, 49.0, 12.0, isDone = true)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        repository = mockk(relaxed = true)
        every { repository.observeOpen() } returns flowOf(openMemos)
        every { repository.observeAll() } returns flowOf(allMemos)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `default state is showAll false and open memos`() = runTest(testDispatcher) {
        viewModel = HomeViewModel(repository, CoroutineScope(testDispatcher))
        advanceUntilIdle()
        assertFalse(viewModel.showAll.value)
        assertEquals(openMemos, viewModel.memos.value)
    }

    @Test
    fun `loadAllMemos switches to all memos`() = runTest(testDispatcher) {
        viewModel = HomeViewModel(repository, CoroutineScope(testDispatcher))
        viewModel.loadAllMemos()
        advanceUntilIdle()
        assertTrue(viewModel.showAll.value)
        assertEquals(allMemos, viewModel.memos.value)
    }

    @Test
    fun `loadOpenMemos switches back to open memos`() = runTest(testDispatcher) {
        viewModel = HomeViewModel(repository, CoroutineScope(testDispatcher))
        viewModel.loadAllMemos()
        advanceUntilIdle()
        viewModel.loadOpenMemos()
        advanceUntilIdle()
        assertFalse(viewModel.showAll.value)
        assertEquals(openMemos, viewModel.memos.value)
    }

    @Test
    fun `updateMemo with isChecked true calls repository with isDone true`() = runTest {
        viewModel = HomeViewModel(repository, CoroutineScope(testDispatcher))
        val memo = openMemos[0]

        viewModel.updateMemo(memo, isChecked = true)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.updateMemo(memo.copy(isDone = true)) }
    }

    @Test
    fun `updateMemo with isChecked false does not call repository`() = runTest {
        viewModel = HomeViewModel(repository, CoroutineScope(testDispatcher))
        val memo = openMemos[0]

        viewModel.updateMemo(memo, isChecked = false)
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.updateMemo(any()) }
    }
}
