import kotlin.math.roundToInt

// Шаг 1: Класс Товар
data class Product(
    val id: Int,
    val name: String,
    val price: Double
) {
    override fun toString(): String {
        return "$id. $name - ${price}₽"
    }
}

// Шаг 2: Класс Корзина
class ShoppingCart {
    private val items = mutableMapOf<Int, CartItem>()

    data class CartItem(
        val product: Product,
        var quantity: Int
    ) {
        val totalPrice: Double
            get() = product.price * quantity
    }

    // Общая стоимость без скидки
    val totalPrice: Double
        get() = items.values.sumOf { it.totalPrice }

    // Процент скидки
    val discountPercentage: Int
        get() = when {
            totalPrice < 5000 -> 0
            totalPrice < 15000 -> 5
            totalPrice < 50000 -> 10
            else -> 15
        }

    // Сумма скидки
    val discountAmount: Double
        get() = (totalPrice * discountPercentage) / 100

    // Итоговая цена
    val finalPrice: Double
        get() = totalPrice - discountAmount

    // Добавление товара в корзину
    fun addProduct(product: Product, quantity: Int) {
        if (quantity <= 0) return

        items[product.id] = items[product.id]?.let {
            it.copy(quantity = it.quantity + quantity)
        } ?: CartItem(product, quantity)
    }

    // Удаление товара из корзины
    fun removeProduct(productId: Int, quantity: Int): Boolean {
        val item = items[productId] ?: return false

        if (quantity >= item.quantity) {
            items.remove(productId)
        } else {
            items[productId] = item.copy(quantity = item.quantity - quantity)
        }
        return true
    }

    // Получение списка товаров в корзине
    fun getItems(): List<CartItem> = items.values.toList()

    // Очистка корзины
    fun clear() {
        items.clear()
    }

    // Проверка пуста ли корзина
    fun isEmpty(): Boolean = items.isEmpty()
}

// Главная функция
fun main() {
    // Список товаров магазина
    val products = listOf(
        Product(1, "Игровой ноутбук", 75000.0),
        Product(2, "Беспроводная мышь", 2500.0),
        Product(3, "Механическая клавиатура", 4500.0),
        Product(4, "Монитор 24 дюйма", 15000.0),
        Product(5, "Наушники беспроводные", 8000.0),
        Product(6, "Веб-камера", 3500.0),
        Product(7, "Игровая консоль", 40000.0),
        Product(8, "Смартфон", 35000.0),
        Product(9, "Планшет", 25000.0),
        Product(10, "Умные часы", 12000.0),
        Product(11, "Внешний жесткий диск 1TB", 5000.0),
        Product(12, "SSD накопитель 500GB", 4000.0),
        Product(13, "Компьютерные колонки", 6000.0),
        Product(14, "МФУ принтер", 9000.0),
        Product(15, "Роутер Wi-Fi 6", 7000.0)
    )

    val cart = ShoppingCart()

    println("=== ДОБРО ПОЖАЛОВАТЬ В МАГАЗИН ЭЛЕКТРОНИКИ ===\n")

    // Показываем каталог товаров
    showProducts(products)

    var shopping = true
    while (shopping) {
        println("\n=== ВЫБЕРИТЕ ДЕЙСТВИЕ ===")
        println("1. Добавить товар в корзину")
        println("2. Удалить товар из корзины")
        println("3. Завершить покупку")
        print("\nВаш выбор (1-3): ")

        when (readlnOrNull()?.toIntOrNull()) {
            1 -> {
                addToCart(products, cart)
                showCurrentCart(cart)
            }
            2 -> {
                removeFromCart(cart)
                showCurrentCart(cart)
            }
            3 -> {
                shopping = false
                completePurchase(cart)
            }
            else -> println("Неверный ввод. Пожалуйста, выберите действие от 1 до 3.")
        }
    }
}

// Показать каталог товаров
fun showProducts(products: List<Product>) {
    println("\n=== КАТАЛОГ ТОВАРОВ ===")
    products.forEach { println(it) }
}

// Добавить товар в корзину
fun addToCart(products: List<Product>, cart: ShoppingCart) {
    print("\nВведите номер товара и количество через пробел (например: '2 1'): ")

    val input = readlnOrNull()?.split(" ")?.mapNotNull { it.toIntOrNull() }
    if (input?.size == 2) {
        val (productId, quantity) = input
        val product = products.find { it.id == productId }

        if (product != null && quantity > 0) {
            cart.addProduct(product, quantity)
            println("✓ Товар '${product.name}' добавлен в корзину (количество: $quantity)")
        } else {
            println("✗ Неверный номер товара или количество")
        }
    } else {
        println("✗ Неверный формат ввода. Используйте: номер_товара количество")
    }
}

// Удалить товар из корзины
fun removeFromCart(cart: ShoppingCart) {
    if (cart.isEmpty()) {
        println("Корзина пуста")
        return
    }

    // Показываем текущую корзину
    println("\nТекущая корзина:")
    showCartItems(cart)

    print("\nВведите номер товара из корзины и количество для удаления через пробел: ")

    val input = readlnOrNull()?.split(" ")?.mapNotNull { it.toIntOrNull() }
    if (input?.size == 2) {
        val (productId, quantity) = input

        if (cart.removeProduct(productId, quantity)) {
            println("✓ Товар удален из корзины")
        } else {
            println("✗ Товар с номером $productId не найден в корзине")
        }
    } else {
        println("✗ Неверный формат ввода. Используйте: номер_товара количество")
    }
}

// Показать текущее состояние корзины после каждого действия
fun showCurrentCart(cart: ShoppingCart) {
    if (cart.isEmpty()) {
        println("\nКорзина пуста")
        return
    }

    println("\n" + "=".repeat(80))
    println("ТЕКУЩАЯ КОРЗИНА:")
    println("=".repeat(80))

    val items = cart.getItems()
    items.forEachIndexed { index, item ->
        val discountPerItem = (item.product.price * cart.discountPercentage) / 100
        val finalPricePerItem = item.product.price - discountPerItem
        val totalForItem = finalPricePerItem * item.quantity

        println("${index + 1}. ${item.product.name}")
        println("   Цена без скидки: ${item.product.price}₽ × ${item.quantity} = ${item.totalPrice}₽")
        println("   Скидка: ${cart.discountPercentage}%")
        println("   Итого за позицию: ${"%.2f".format(totalForItem)}₽")
        println("-".repeat(40))
    }

    println("\nОБЩАЯ СУММА:")
    println("Сумма без скидки: ${"%.2f".format(cart.totalPrice)}₽")
    println("Процент скидки: ${cart.discountPercentage}%")
    println("Сумма скидки: ${"%.2f".format(cart.discountAmount)}₽")
    println("ИТОГО К ОПЛАТЕ: ${"%.2f".format(cart.finalPrice)}₽")
    println("=".repeat(80))
}

// Показать только список товаров в корзине (для удаления)
fun showCartItems(cart: ShoppingCart) {
    val items = cart.getItems()
    if (items.isEmpty()) {
        println("Корзина пуста")
        return
    }

    items.forEachIndexed { index, item ->
        println("${item.product.id}. ${item.product.name} - ${item.quantity} шт. - ${item.totalPrice}₽")
    }
}

// Завершить покупку
fun completePurchase(cart: ShoppingCart) {
    println("\n" + "=".repeat(80))
    if (cart.isEmpty()) {
        println("Корзина пуста. Спасибо за визит!")
        return
    }

    println("ВАШ ЧЕК:")
    println("=".repeat(80))

    val items = cart.getItems()
    var totalItems = 0

    items.forEach { item ->
        totalItems += item.quantity
        val discountPerItem = (item.product.price * cart.discountPercentage) / 100
        val finalPricePerItem = item.product.price - discountPerItem
        val totalForItem = finalPricePerItem * item.quantity

        println("${item.product.name}")
        println("   Цена: ${item.product.price}₽ × ${item.quantity} = ${item.totalPrice}₽")
        println("   Скидка: ${cart.discountPercentage}%")
        println("   Итого: ${"%.2f".format(totalForItem)}₽")
        println("-".repeat(40))
    }

    println("\nФИНАЛЬНЫЙ ИТОГ:")
    println("Количество позиций: ${items.size}")
    println("Общее количество товаров: $totalItems")
    println("Общая сумма без скидки: ${"%.2f".format(cart.totalPrice)}₽")
    println("Процент скидки: ${cart.discountPercentage}%")
    println("Сумма скидки: ${"%.2f".format(cart.discountAmount)}₽")
    println("ИТОГО К ОПЛАТЕ: ${"%.2f".format(cart.finalPrice)}₽")
    println("=".repeat(80))
    println("\nСпасибо за покупку! Ждем вас снова!")
}

// Вспомогательная функция для форматирования чисел
fun Double.format(decimals: Int): String {
    return "%.${decimals}f".format(this)
}