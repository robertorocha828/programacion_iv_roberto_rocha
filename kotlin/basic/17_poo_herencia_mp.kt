open class Persona(val nombre: String){
    fun mostrarNombre(){
        println("Persona: $nombre")
    }
}

class AspiranteBecado(nombre: String, val nota: Double):
    Persona(nombre){
        fun mostrarNota(){
            println("Nota: $nota / 10")
        }
    }

fun main(){
    val aspirante = AspiranteBecado("Roberto Rocha", 9.5)
    aspirante.mostrarNombre()
    aspirante.mostrarNota()
}
