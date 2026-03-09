package com.sap.codelab.repository

import com.sap.codelab.model.Memo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlin.math.cos
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RepositoryTest {

    private lateinit var dao: MemoDao
    private lateinit var repo: Repository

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
        dao = mockk(relaxed = true)
        repo = Repository(dao)
    }

    @Test
    fun `getMemosInRadius computes and passes all params to DAO`() = runTest {
        val latSlot = slot<Double>()
        val lngSlot = slot<Double>()
        val cosLatSqSlot = slot<Double>()
        val radiusDegSqSlot = slot<Double>()

        coEvery {
            dao.getMemosInRadius(capture(latSlot), capture(lngSlot), capture(cosLatSqSlot), capture(radiusDegSqSlot))
        } returns emptyList()

        val lat = 37.7749 // San Francisco
        val lng = -122.4194
        val radiusMeters = 500.0
        repo.getMemosInRadius(lat = lat, lng = lng, radiusMeters = radiusMeters)

        assertEquals(lat, latSlot.captured, 0.0)
        assertEquals(lng, lngSlot.captured, 0.0)

        val cosLat = cos(Math.toRadians(lat))
        assertEquals(cosLat * cosLat, cosLatSqSlot.captured, 1e-12)

        val earthRadius = 6_371_000.0
        val latDeg = Math.toDegrees(radiusMeters / earthRadius)
        assertEquals(latDeg * latDeg, radiusDegSqSlot.captured, 1e-15)
    }

    @Test
    fun `getMemosInRadius returns DAO results`() = runTest {
        val memos = listOf(testMemo, testMemo.copy(id = 2L))
        coEvery { dao.getMemosInRadius(any(), any(), any(), any()) } returns memos

        val result = repo.getMemosInRadius(lat = 48.0, lng = 11.0, radiusMeters = 200.0)

        assertEquals(memos, result)
    }

    @Test
    fun `saveMemo delegates to dao insert`() = runTest {
        repo.saveMemo(testMemo)
        coVerify(exactly = 1) { dao.insert(testMemo) }
    }

    @Test
    fun `updateMemo delegates to dao update`() = runTest {
        repo.updateMemo(testMemo)
        coVerify(exactly = 1) { dao.update(testMemo) }
    }

    @Test
    fun `getMemoById returns memo from DAO`() = runTest {
        coEvery { dao.getMemoById(1L) } returns testMemo

        val result = repo.getMemoById(1L)

        assertEquals(testMemo, result)
        coVerify(exactly = 1) { dao.getMemoById(1L) }
    }

    @Test
    fun `observeAll returns DAO flow`() {
        val flow = flowOf(listOf(testMemo))
        every { dao.observeAll() } returns flow

        val result = repo.observeAll()

        assertEquals(flow, result)
    }

    @Test
    fun `observeOpen returns DAO flow`() {
        val flow = flowOf(listOf(testMemo))
        every { dao.observeOpen() } returns flow

        val result = repo.observeOpen()

        assertEquals(flow, result)
    }

    @Test
    fun `markMemosNotified delegates to dao markNotified`() = runTest {
        repo.markMemosNotified(1L)
        coVerify(exactly = 1) { dao.markNotified(1L, any()) }
    }
}
