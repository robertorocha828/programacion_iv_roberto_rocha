package com.ute.techdash_mp.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities  = [TareaEntity::class, EtiquetaEntity::class],
    version   = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tareasDao(): TareasDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Datos iniciales (seed) — tareas de admisión de ejemplo
                            sembrarDatos(db)
                        }
                    })
                    // Manejo de migraciones
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
                db
            }
        }

        // Etiquetas y tareas iniciales (valores de ejemplo, notas sobre 10)
        private fun sembrarDatos(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT INTO etiquetas (nombre, color) VALUES ('Documentos', '#1976D2')")
            db.execSQL("INSERT INTO etiquetas (nombre, color) VALUES ('Entrevista', '#7B1FA2')")
            db.execSQL("INSERT INTO etiquetas (nombre, color) VALUES ('Pagos', '#388E3C')")
            db.execSQL("INSERT INTO etiquetas (nombre, color) VALUES ('Notas', '#F57C00')")

            val ahora = System.currentTimeMillis()
            val tareas = listOf(
                // titulo, descripcion, completada, prioridad, etiqueta
                arrayOf("Revisar documentos de Roberto Rocha", "Copia de cédula, título de bachiller y certificado de notas", 0, 3, "Documentos"),
                arrayOf("Agendar entrevista de Hernán Varas", "Mecánica Automotriz · jornada vespertina", 0, 2, "Entrevista"),
                arrayOf("Registrar nota del examen de Christian Cañar", "Electricidad · nota 8.0 / 10", 0, 2, "Notas"),
                arrayOf("Confirmar pago de inscripción de Eduardo Pérez", "Derecho de inscripción: 25.00 USD", 1, 1, "Pagos"),
                arrayOf("Publicar resultados de Josué Ruiz", "Desarrollo de Software · nota 7.5 / 10", 0, 3, "Notas"),
                arrayOf("Entregar carné a Carlos Baños", "Mecánica Automotriz · matrícula confirmada", 1, 1, "Documentos")
            )
            tareas.forEachIndexed { i, t ->
                db.execSQL(
                    "INSERT INTO tareas (titulo, descripcion, completada, prioridad, creadaEn, etiqueta) VALUES (?, ?, ?, ?, ?, ?)",
                    arrayOf<Any?>(t[0], t[1], t[2], t[3], ahora - i * 60_000L, t[4])
                )
            }
        }
    }
}