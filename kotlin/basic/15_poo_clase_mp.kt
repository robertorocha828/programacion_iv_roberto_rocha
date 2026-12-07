class Aspirante{
    var nombre = ""
    var nota = 0.0 
}

class Postulacion(var carrera:String, var cupos:Int=0){
    fun abrirInscripcion(){
        println("Abriendo inscripción para $carrera")
    }

    fun robertoPuedeMatricularse( nota: Double=0.0){
        if (nota >= 7.0 && cupos > 0){
            println("Roberto Rocha puede matricularse en $carrera")
        }else{
           println("Roberto Rocha no puede matricularse en $carrera") 
        }
    }
}

fun main(){
    val aspirante1=Aspirante()
    aspirante1.nombre="Roberto Rocha"
    val aspirante2=Aspirante()
    aspirante2.nombre="Hernán Varas"
    aspirante2.nota=8.5
    println("${aspirante1.nombre}: ${aspirante1.nota}")
    println("${aspirante2.nombre}: ${aspirante2.nota}")
    val postulacion1=Postulacion("Desarrollo de Software", 5)
    val postulacion2=Postulacion("Mecánica Automotriz", 15)
    postulacion1.abrirInscripcion()
    postulacion2.abrirInscripcion()
    println("${postulacion1.carrera}")
    println("${postulacion2.carrera}")
    postulacion1.robertoPuedeMatricularse(8.5)
    postulacion2.robertoPuedeMatricularse(5.5)
    

}
