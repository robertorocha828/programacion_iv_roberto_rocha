package com.ute.componentes.model

data class Aspirante(
    val id:              Int,
    val nombre:          String,
    val email:           String,
    val celular:         String,
    val carrera:         String  = "Por definir",
    val nota:            Double? = null,   // nota del examen de acceso, sobre 10
    val preseleccionado: Boolean = false
)

// Lista de muestra — la usamos en todos los pasos (datos de ejemplo)
val aspirantesDeMuestra = listOf(
    Aspirante(1, "Roberto Rocha",    "roberto.rocha@example.com",    "+593 99 111 2222", "Desarrollo de Software", 9.5, preseleccionado = true),
    Aspirante(2, "Hernán Varas",     "hernan.varas@example.com",     "+593 99 333 4444", "Mecánica Automotriz",    8.5),
    Aspirante(3, "Christian Cañar",  "christian.canar@example.com",  "+593 99 555 6666", "Electricidad",           8.0, preseleccionado = true),
    Aspirante(4, "Eduardo Pérez",    "eduardo.perez@example.com",    "+593 99 777 8888", "Gastronomía",            9.0),
    Aspirante(5, "Josué Ruiz",       "josue.ruiz@example.com",       "+593 99 999 0000", "Desarrollo de Software", 7.5),
    Aspirante(6, "Carlos Baños",     "carlos.banos@example.com",     "+593 98 111 2222", "Mecánica Automotriz",    7.0),
    Aspirante(7, "Camila Andrade",   "camila.andrade@example.com",   "+593 98 333 4444", "Enfermería",             9.2, preseleccionado = true),
    Aspirante(8, "Joselyn Quishpe",  "joselyn.quishpe@example.com",  "+593 98 555 6666", "Enfermería",             8.7),
)