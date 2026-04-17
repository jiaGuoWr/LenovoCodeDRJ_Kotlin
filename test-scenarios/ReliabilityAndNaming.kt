package test.scenarios

/**
 * 可靠性和命名规范测试文件
 */

// ❌ KT-EXC001: printStackTrace 使用
class ReliabilityViolations {

    fun unsafeExceptionHandling() {
        try {
            riskyOperation()
        } catch (e: Exception) {
            // 危险：使用 printStackTrace
            e.printStackTrace()
        }

        try {
            anotherRiskyOperation()
        } catch (e: RuntimeException) {
            // 危险：打印堆栈信息
            println(e.stackTraceToString())
            println(e.stackTrace)
        }
    }

    // ✅ 正确的方式
    fun safeExceptionHandling() {
        try {
            riskyOperation()
        } catch (e: Exception) {
            // 使用日志框架
            println("Operation failed: ${e.message}")
            // logger.error("Operation failed", e)
        }
    }

    private fun riskyOperation() {
        throw RuntimeException("Something went wrong")
    }

    private fun anotherRiskyOperation() {
        throw IllegalStateException("Invalid state")
    }
}

// ❌ KT-NAME001: 命名规范违规
class naming_violations {  // 应该是 NamingViolations

    fun GetUserData() {  // 应该是 getUserData
        val user_count = 0  // 应该是 userCount
    }

    fun ProcessOrder(orderID: String) {  // 应该是 processOrder, orderId
        val TotalAmount = 100  // 应该是 totalAmount
    }

    companion object {
        const val maxSize = 100  // 应该是 MAX_SIZE
        const val default_timeout = 30  // 应该是 DEFAULT_TIMEOUT
    }
}

// ✅ 正确的命名
class NamingConventions {

    fun getUserData(): UserData {
        val userCount = 0
        return UserData()
    }

    fun processOrder(orderId: String) {
        val totalAmount = 100
    }

    companion object {
        const val MAX_SIZE = 100
        const val DEFAULT_TIMEOUT = 30
    }
}
