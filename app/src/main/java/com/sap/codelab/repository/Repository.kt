package com.sap.codelab.repository

import com.sap.codelab.model.Memo
import kotlin.math.cos
import kotlinx.coroutines.flow.Flow

/**
 * The repository is used to retrieve data from a data source.
 */
internal class Repository(private val dao: MemoDao) : IMemoRepository {

    override suspend fun saveMemo(memo: Memo) {
        dao.insert(memo)
    }

    override suspend fun updateMemo(memo: Memo) {
        dao.update(memo)
    }

    override fun observeAll(): Flow<List<Memo>> = dao.observeAll()

    override fun observeOpen(): Flow<List<Memo>> = dao.observeOpen()

    override suspend fun getMemoById(id: Long): Memo? = dao.getMemoById(id)

    override suspend fun getMemosInRadius(lat: Double, lng: Double, radiusMeters: Double): List<Memo> {
        val latDeg = Math.toDegrees(radiusMeters / EARTH_RADIUS_METERS)
        val cosLat = cos(Math.toRadians(lat))
        return dao.getMemosInRadius(
            lat, lng,
            cosLat * cosLat, latDeg * latDeg
        )
    }

    override suspend fun markMemosNotified(id: Long) {
        dao.markNotified(id, System.currentTimeMillis())
    }

    companion object {
        private const val EARTH_RADIUS_METERS = 6_371_000.0
    }
}
