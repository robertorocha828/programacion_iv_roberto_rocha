package com.ute.catalogo.model


data class Carrera(
    val id:      Int,
    val nombre:  String,
    val arancel: Double,
    val area:    String,
    val cupos:   Int,
    val abierta: Boolean = true
)


data class CarreraApi(
    val id:          Int,
    val nombre:      String,
    val slug:        String,
    val arancel:     String,
    val cupos:       Int,
    val abierta:     Boolean,
    val url_imagen:  String,
    val nombre_area: String
)

data class RespuestaPaginada(
    val count:    Int,
    val next:     String?,
    val previous: String?,
    val results:  List<CarreraApi>
)


val carrerasDeMuestra = listOf(
    Carrera(1, "Desarrollo de Software",     480.00, "Tecnologías de la Información", 40),
    Carrera(2, "Mecánica Automotriz",        450.00, "Automotriz",                    30),
    Carrera(3, "Enfermería",                 520.00, "Salud",                         25, abierta = false),
    Carrera(4, "Electricidad",               430.00, "Energía y Electricidad",        35),
    Carrera(5, "Gastronomía",                410.00, "Turismo y Hospitalidad",        28),
    Carrera(6, "Diseño Gráfico",             400.00, "Diseño y Comunicación",         30),
    Carrera(7, "Administración",             390.00, "Administración y Negocios",     45),
    Carrera(8, "Redes y Telecomunicaciones", 470.00, "Tecnologías de la Información", 22),
)