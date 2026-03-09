package com.sap.codelab.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sap.codelab.model.Memo
import kotlinx.coroutines.flow.Flow

/**
 * The Dao representation of a Memo.
 */
@Dao
internal interface MemoDao {

    /**
     * @return all memos that are currently in the database.
     */
    @Query("SELECT * FROM memo")
    fun observeAll(): Flow<List<Memo>>

    /**
     * @return all memos that are currently in the database and have not yet been marked as "done".
     */
    @Query("SELECT * FROM memo WHERE isDone = 0")
    fun observeOpen(): Flow<List<Memo>>

    /**
     * Inserts the given Memo into the database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memo: Memo)

    /**
     * Updates the given Memo in the database.
     */
    @Update
    suspend fun update(memo: Memo)

    /**
     * @return the memo whose id matches the given id.
     */
    @Query("SELECT * FROM memo WHERE id = :memoId")
    suspend fun getMemoById(memoId: Long): Memo?

    @Query(
        "SELECT * FROM memo WHERE isDone = 0 AND reminderDate = 0 " +
            "AND ((reminderLatitude - :lat) * (reminderLatitude - :lat) " +
            "+ (reminderLongitude - :lng) * (reminderLongitude - :lng) * :cosLatSq) " +
            "<= :radiusDegSq"
    )
    suspend fun getMemosInRadius(
        lat: Double, lng: Double,
        cosLatSq: Double, radiusDegSq: Double
    ): List<Memo>

    @Query("UPDATE memo SET reminderDate = :timestamp WHERE id = :id")
    suspend fun markNotified(id: Long, timestamp: Long)
}
