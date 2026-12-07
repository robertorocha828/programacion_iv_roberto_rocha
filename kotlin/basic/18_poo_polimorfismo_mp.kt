open class EvaluadorGeneral(){
    open fun evaluarAspirante(){
        println("Evaluando los documentos del aspirante")
    }
}

class EvaluadorExamen: EvaluadorGeneral(){
    override fun evaluarAspirante(){
        println("Calificando el examen de Roberto Rocha sobre 10")
    }
}

class EvaluadorEntrevista: EvaluadorGeneral(){
    override fun evaluarAspirante(){
        println("Entrevistando a Hernán Varas")
    }
}

fun main(){
    val evaluador1 = EvaluadorExamen()
    val evaluador2 = EvaluadorEntrevista()
    evaluador1.evaluarAspirante()
    evaluador2.evaluarAspirante()
}

