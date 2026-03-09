package com.sap.codelab.repository

import com.sap.codelab.model.Memo
import kotlinx.coroutines.flow.Flow

/**
 * Interface for a repository offering memo related CRUD operations.
 */
internal interface IMemoRepository {

    /**
     * Saves the given memo to the database.
     */
    suspend fun saveMemo(memo: Memo)

    /**
     * Updates the given memo in the database.
     */
    suspend fun updateMemo(memo: Memo)

    /**
     * @return all memos currently in the database as a Flow.
     */
    fun observeAll(): Flow<List<Memo>>

    /**
     * @return all memos currently in the database, except those that have been marked as "done", as a Flow.
     */
    fun observeOpen(): Flow<List<Memo>>

    /**
     * @return the memo whose id matches the given id.
     */
    suspend fun getMemoById(id: Long): Memo?

    /**
     * @return all open memos within the given radius of the given coordinates.
     */
    suspend fun getMemosInRadius(lat: Double, lng: Double, radiusMeters: Double): List<Memo>

    /**
     * Marks the memo with the given id as notified.
     */
    suspend fun markMemosNotified(id: Long)
}
