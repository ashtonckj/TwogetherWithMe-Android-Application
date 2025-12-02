package com.ashtonckj.twogetherwithme.feature_appointment.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus

@Database(
    entities = [AppointmentEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(AppointmentConverters::class)
abstract class AppointmentDatabase : RoomDatabase() {
    abstract fun appointmentDao(): AppointmentDao

    companion object {
        @Volatile
        private var INSTANCE: AppointmentDatabase? = null

        fun getDatabase(context: Context): AppointmentDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppointmentDatabase::class.java,
                    "appointment_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class AppointmentConverters {
    @TypeConverter
    fun fromAppointmentStatus(status: AppointmentStatus): String {
        return status.name
    }

    @TypeConverter
    fun toAppointmentStatus(status: String): AppointmentStatus {
        return AppointmentStatus.valueOf(status)
    }
}