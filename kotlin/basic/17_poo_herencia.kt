open class Vehiculo(val nombre: String){
    fun mostrarNombre(){
        println("Vehiculo: $nombre")
    }
}

class NaveInterspecial(nombre: String, val energia: Int):
    Vehiculo(nombre){
        fun mostrarEnergia(){
            println("Energia: $energia")
        }
    }

fun main(){
    val nave = NaveInterspecial("Vave Interdimensional", 100)
    nave.mostrarNombre()
    nave.mostrarEnergia()
}