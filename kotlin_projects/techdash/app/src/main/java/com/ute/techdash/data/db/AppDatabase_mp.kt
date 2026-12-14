package com.ute.techdash.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base de datos Room dedicada a la gestión de eventos y conferencias (versión _mp).
 * Usa un archivo SQLite independiente ("eventos_conferencias_mp.db") e inserta datos
 * semilla realistas de salas, ponentes, sesiones y aforos al crearse por primera vez.
 */
@Database(
    entities     = [TareaEntity_mp::class, EtiquetaEntity_mp::class],
    version      = 1,
    exportSchema = false
)
abstract class AppDatabase_mp : RoomDatabase() {
    abstract fun tareasDaoMp(): TareasDao_mp

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase_mp? = null

        fun getInstance(context: Context): AppDatabase_mp {
            return INSTANCE ?: synchronized(this) {
                val ahora = System.currentTimeMillis()
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase_mp::class.java,
                    "eventos_conferencias_mp.db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Salas iniciales del centro de convenciones
                            db.execSQL(
                                """
                                INSERT INTO salas_evento_mp (nombreSala, capacidadTotal, ubicacionPiso, colorHex) VALUES
                                ('Auditorio Magna A', 200, 'Nivel 1 - Ala Norte', '#1565C0'),
                                ('Sala Innovación B', 80, 'Nivel 2 - Pabellón Central', '#2E7D32'),
                                ('Laboratorio Cloud 3', 45, 'Nivel 2 - Ala Este', '#EF6C00'),
                                ('Salón Ejecutivo VIP', 60, 'Nivel 3 - Terraza', '#6A1B9A')
                                """.trimIndent()
                            )
                            // Sesiones y ponencias iniciales con datos de acreditación
                            db.execSQL(
                                """
                                INSERT INTO sesiones_evento_mp
                                (tituloSesion, ponente, sala, horario, aforoMaximo, asistentesAcreditados, controlAccesoCerrado, nivelSesion, creadaEn)
                                VALUES
                                ('Keynote Inaugural: IA Generativa en Producción', 'Dra. Elena Torres', 'Auditorio Magna A', '09:00 - 10:30', 200, 178, 0, 3, $ahora),
                                ('Workshop: Kotlin Multiplatform & Compose', 'Ing. Mateo Valdés', 'Laboratorio Cloud 3', '11:00 - 13:00', 45, 41, 0, 2, ${ahora - 60_000}),
                                ('Arquitecturas Zero-Trust en Eventos Masivos', 'MSc. Sofía Mendoza', 'Sala Innovación B', '14:30 - 15:30', 80, 52, 0, 1, ${ahora - 120_000}),
                                ('Mesa Redonda VIP: Liderazgo Técnico 2027', 'Dr. Carlos Andrade', 'Salón Ejecutivo VIP', '16:00 - 17:15', 60, 60, 1, 3, ${ahora - 180_000})
                                """.trimIndent()
                            )
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
