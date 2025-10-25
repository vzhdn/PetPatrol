
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.bignerdranch.android.petPatrol.Pet
import database.PetDao
import database.PetTypeConverters

@Database(entities = [ Pet::class], version=4)
@TypeConverters(PetTypeConverters::class)
abstract class PetDatabase : RoomDatabase(){
    abstract fun petDao(): PetDao

}

val migration_1_2 = object : Migration(1,2){
    override fun migrate(database: SupportSQLiteDatabase){
        database.execSQL(
            "ALTER TABLE Pet ADD COLUMN suspect TEXT NOT NULL DEFAULT ''"
        )
    }
}

val migration_2_3 = object : Migration(2, 3){
    override fun migrate(database: SupportSQLiteDatabase){
        database.execSQL(
            "ALTER TABLE Pet ADD COLUMN photoFileName TEXT"
        )
    }
}
val migration_3_4 = object : Migration(3, 4){
    override fun migrate(database: SupportSQLiteDatabase){
        database.execSQL(
            "ALTER TABLE Pet ADD COLUMN species TEXT NOT NULL DEFAULT 'Other'" // Default matches your data class
        )
        // Add the 'breed' column (TEXT for String)
        database.execSQL(
            "ALTER TABLE Pet ADD COLUMN breed TEXT NOT NULL DEFAULT ''"
        )
        // Add the 'colour' column (TEXT for String)
        database.execSQL(
            "ALTER TABLE Pet ADD COLUMN colour TEXT NOT NULL DEFAULT ''"
        )
        // Add the 'lon' column (REAL for Double)
        database.execSQL(
            "ALTER TABLE Pet ADD COLUMN lon REAL NOT NULL DEFAULT 0.0"
        )
        // Add the 'lat' column (REAL for Double)
        database.execSQL(
            "ALTER TABLE Pet ADD COLUMN lat REAL NOT NULL DEFAULT 0.0"
        )
    }
}
