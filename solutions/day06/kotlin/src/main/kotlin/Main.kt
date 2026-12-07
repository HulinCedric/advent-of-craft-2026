import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val code = runRation(args.toList(), System.out)
    System.out.flush()
    exitProcess(code)
}
