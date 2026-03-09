package com.sap.codelab.repository

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal val MIGRATION_1_TO_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `memo_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `reminderDate` INTEGER NOT NULL,
                `reminderLatitude` REAL NOT NULL,
                `reminderLongitude` REAL NOT NULL,
                `isDone` INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO `memo_new` (
                `id`, `title`, `description`, `reminderDate`,
                `reminderLatitude`, `reminderLongitude`, `isDone`
            )
            SELECT
                `id`, `title`, `description`, `reminderDate`,
                CAST(`reminderLatitude` AS REAL),
                CAST(`reminderLongitude` AS REAL),
                `isDone`
            FROM `memo`
            """.trimIndent()
        )

        db.execSQL("DROP TABLE `memo`")
        db.execSQL("ALTER TABLE `memo_new` RENAME TO `memo`")
    }
}
