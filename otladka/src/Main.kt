import java.io.File
import java.io.FileNotFoundException

/**
 * Класс для хранения входных данных задачи.
 * @property S свободное место на диске
 * @property N количество пользователей
 * @property files список размеров файлов пользователей
 */
data class InputData(val S: Int, val N: Int, val files: List<Int>)

/**
 * Отладочный класс для вывода промежуточной информации.
 * В реальном коде можно включать/отключать вывод.
 */
class Debug(private val enabled: Boolean = true) {
    fun log(message: String) {
        if (enabled) {
            println("[DEBUG] $message")
        }
    }
}

/**
 * Чтение данных из файла.
 * @param filename имя файла с входными данными
 * @return объект InputData
 * @throws FileNotFoundException если файл не найден
 * @throws IllegalArgumentException если данные не соответствуют ограничениям
 */
fun readFromFile(filename: String): InputData {
    val lines = File(filename).readLines()
    if (lines.isEmpty()) throw IllegalArgumentException("Файл пуст")

    val firstLine = lines[0].trim().split("\\s+".toRegex())
    if (firstLine.size != 2) throw IllegalArgumentException("Первая строка должна содержать два числа")

    val S = firstLine[0].toIntOrNull() ?: throw IllegalArgumentException("Некорректное значение S")
    val N = firstLine[1].toIntOrNull() ?: throw IllegalArgumentException("Некорректное значение N")

    // Проверка ограничений
    if (S <= 0 || S > 10000) throw IllegalArgumentException("S должно быть натуральным числом ≤ 10000")
    if (N <= 0 || N > 3000) throw IllegalArgumentException("N должно быть натуральным числом ≤ 3000")

    val files = mutableListOf<Int>()
    for (i in 1..N) {
        if (i >= lines.size) throw IllegalArgumentException("Недостаточно строк с данными файлов")
        val size = lines[i].trim().toIntOrNull() ?: throw IllegalArgumentException("Некорректный размер файла в строке ${i+1}")
        if (size <= 0 || size > 100) throw IllegalArgumentException("Размер файла должен быть натуральным числом ≤ 100")
        files.add(size)
    }

    return InputData(S, N, files)
}
/**
 * Решение задачи.
 * @param data входные данные
 * @return пара (максимальное число пользователей, максимальный размер файла в оптимальном наборе)
 */
fun solve(data: InputData, debug: Debug = Debug(false)): Pair<Int, Int> {
    val (S, _, files) = data
    val sorted = files.sorted()
    debug.log("Отсортированные файлы: $sorted")

    // Жадный поиск максимального количества K
    var sum = 0
    var K = 0
    for (size in sorted) {
        if (sum + size <= S) {
            sum += size
            K++
        } else {
            break
        }
    }
    debug.log("Максимальное количество пользователей K = $K, сумма = $sum")

    if (K == 0) {
        // Ни одного файла не помещается
        return Pair(0, 0)
    }

    // Базовый набор — первые K файлов
    val baseSet = sorted.take(K)
    val sumK = baseSet.sum()
    val last = baseSet.last() // самый большой в базовом наборе
    debug.log("Базовый набор: $baseSet, сумма = $sumK, последний = $last")

    // Рассматриваем оставшиеся файлы (от больших к меньшим)
    val remaining = sorted.drop(K).sortedDescending()
    debug.log("Оставшиеся файлы (по убыванию): $remaining")

    var maxSize = last
    for (candidate in remaining) {
        if (candidate <= last) {
            // Если кандидат меньше или равен last, он не может увеличить максимум,
            // и дальше идут только меньшие, поэтому можно остановиться
            break
        }
        // Проверяем возможность замены самого большого из базового набора
        if (sumK - last + candidate <= S) {
            maxSize = candidate
            debug.log("Найден подходящий кандидат: $candidate")
            break
        }
    }

    return Pair(K, maxSize)
}

/**
 * Небольшой юнит-тест на примере из условия.
 */
fun testExample() {
    val inputData = InputData(100, 4, listOf(80, 30, 50, 40))
    val (count, maxFile) = solve(inputData, Debug(true))
    val expectedCount = 2
    val expectedMaxFile = 50
    println("Тест примера: ожидается ($expectedCount, $expectedMaxFile), получено ($count, $maxFile)")
    assert(count == expectedCount) { "Ошибка: количество пользователей" }
    assert(maxFile == expectedMaxFile) { "Ошибка: максимальный размер файла" }
    println("Тест пройден успешно")
}

fun main(args: Array<String>) {
    // Запуск теста
    testExample()

    // Основная обработка файла (предполагается, что файл называется "26.txt")
    try {
        val filename = if (args.isNotEmpty()) args[0] else "26.txt"
        val data = readFromFile(filename)
        val (count, maxFile) = solve(data, Debug(true))
        println("$count $maxFile")
    } catch (e: FileNotFoundException) {
        println("Ошибка: файл не найден")
    } catch (e: IllegalArgumentException) {
        println("Ошибка в данных: ${e.message}")
    }
}