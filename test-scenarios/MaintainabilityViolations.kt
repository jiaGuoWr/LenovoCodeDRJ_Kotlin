package test.scenarios

/**
 * 可维护性和本地化测试文件
 */

// ❌ KT-CODE001: 注释中包含代码
class MaintainabilityViolations {

    // 这是原来的实现方式，暂时保留
    // fun oldMethod() {
    //     val data = fetchOldData()
    //     process(data)
    // }

    // val oldConfig = mapOf(
    //     "timeout" to 30,
    //     "retry" to 3
    // )

    // 使用新的实现
    fun newMethod() {
        val data = fetchNewData()

        process(data)
    }

    // TODO: 优化性能
    // fun optimizedVersion() {
    //     // 将来的优化实现w
    // }

    // ❌ KT-CHN001: 注释中使用中文

    // 这是一个测试方法
    fun testMethod() {
        // 获取用户数据
        val user = getUser()
        // 处理用户信息
        processUser(user)
    }

    // 检查用户权限
    fun checkPermission(userId: String): Boolean {
        // 查询数据库
        return true
    }

    private fun fetchOldData(): String = "old"
    private fun fetchNewData(): String = "new"
    private fun process(data: String) {}
    private fun getUser(): String = "user"
    private fun processUser(user: String) {}
}

// ✅ 正确的注释风格
class GoodMaintainability {

    /**
     * Fetches user data from the database.
     *
     * @param userId The unique identifier of the user
     * @return User data object
     */
    fun fetchUserData(userId: String): UserData {
        // Implementation here
        return UserData()
    }

    // FIXME: Need to add caching for better performance
    fun processLargeDataSet() {
        // TODO: Implement pagination
    }

    /**
     * NOTE: This method is deprecated. Use fetchUserDataV2 instead.
     */
    @Deprecated("Use fetchUserDataV2 instead")
    fun oldFetchMethod() {
    }
}

class UserData
