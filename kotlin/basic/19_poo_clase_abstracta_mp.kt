abstract class Tramite{
    abstract fun procesar()
}

class InscripcionEnLinea : Tramite(){
    override fun procesar(){
        println("Procesando la inscripción en línea de Roberto Rocha")
    }
}

class PagoMatricula : Tramite(){
    override fun procesar(){
        println("Procesando el pago de la matrícula")
    }
}

fun main(){
    val inscripcion = InscripcionEnLinea()
    inscripcion.procesar()
    val pago = PagoMatricula()
    pago.procesar()
}
