class CuentaAspirante(val titular:String){
    private var saldo = 100.0

    fun recargar(cantidad:Double){
        if(cantidad > 0){
            saldo += cantidad
        }else{
            println("Cantidad no válida")
        }
    }
    fun mostrarSaldo(){
        println("Saldo de $titular: $saldo USD")
    }

    fun asignarSaldo(cantidad:Double){
        if(cantidad >= 0){
            saldo = cantidad
        }else{
            println("Cantidad no válida")
        }
    }
}

fun main(){
    val cuenta1 = CuentaAspirante("Roberto Rocha")
    cuenta1.recargar(50.0)
    cuenta1.mostrarSaldo()
    cuenta1.recargar(-10.0)
    cuenta1.asignarSaldo(50.0)
    cuenta1.mostrarSaldo()
}
