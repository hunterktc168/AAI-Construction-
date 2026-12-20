package com.blueprint.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room as RoomDb
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Project::class,
        ProjectSpec::class,
        Room::class,
        Artifact::class,
        ResearchNote::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun projectSpecDao(): ProjectSpecDao
    abstract fun artifactDao(): ArtifactDao
    abstract fun researchNoteDao(): ResearchNoteDao

    companion object {
        private const val DATABASE_NAME = "blueprint.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `project_specs` (
                        `projectId` TEXT NOT NULL,
                        `lotWidth` REAL NOT NULL,
                        `lotDepth` REAL NOT NULL,
                        `buildingType` TEXT NOT NULL,
                        `stories` INTEGER NOT NULL,
                        `targetSqFt` INTEGER NOT NULL,
                        `style` TEXT NOT NULL,
                        `roofType` TEXT NOT NULL,
                        `foundationType` TEXT NOT NULL,
                        `exteriorMaterial` TEXT NOT NULL,
                        `roofingMaterial` TEXT NOT NULL,
                        `flooring` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`projectId`),
                        FOREIGN KEY(`projectId`) REFERENCES `projects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `rooms` (
                        `id` TEXT NOT NULL,
                        `projectId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `width` REAL NOT NULL,
                        `depth` REAL NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`projectId`) REFERENCES `project_specs`(`projectId`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_rooms_projectId` ON `rooms` (`projectId`)",
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: RoomDb.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME,
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
