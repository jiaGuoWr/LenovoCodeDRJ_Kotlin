package test.scenarios

import java.io.*
import java.net.Socket
import java.sql.Connection
import java.sql.Statement
import java.util.Random
import javax.crypto.Cipher

class SecurityViolations {

    // 硬编码密码 - 应该触发 KT-SEC001
    val password = "MySuperSecretPassword123!"
    val apiKey = "sk-1234567890abcdef1234567890"
    val secretToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"
    val privateKey = "-----BEGIN PRIVATE KEY-----\nMIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC..."

    val correctPassword = System.getenv("DB_PASSWORD")
    val correctApiKey = System.getProperty("API_KEY")

    fun unsafeFileOperations(userInput: String) {
        // 危险：直接使用用户输入构建文件路径
        val file = File(userInput)
        val stream = FileInputStream(userInput)

        // 危险：字符串拼接
        val path = "/data/uploads/" + userInput
        val anotherFile = File(path)
    }

    fun safeFileOperations(userInput: String) {
        val safePath = File("/data/uploads").resolve(userInput).normalize()
        if (!safePath.startsWith("/data/uploads")) {
            throw SecurityException("Invalid path")
        }
    }

    fun unsafeSqlQuery(connection: Connection, userName: String, userId: String) {
        val statement = connection.createStatement()

        // 危险：字符串拼接SQL
        val query1 = "SELECT * FROM users WHERE name = '" + userName + "'"
        statement.executeQuery(query1)

        // 危险：字符串模板
        val query2 = "SELECT * FROM orders WHERE user_id = $userId"
        statement.executeQuery(query2)

        // 危险：复杂拼接
        val query3 = "DELETE FROM users WHERE id = " + userId + " AND name = '" + userName + "'"
        statement.executeUpdate(query3)
    }

    fun safeSqlQuery(connection: Connection, userName: String, userId: Int) {
        val preparedStatement = connection.prepareStatement(
            "SELECT * FROM users WHERE name = ? AND id = ?"
        )
        preparedStatement.setString(1, userName)
        preparedStatement.setInt(2, userId)
        preparedStatement.executeQuery()
    }

    fun unsafeDeserialization(input: InputStream) {
        val ois = ObjectInputStream(input)
        val obj = ois.readObject()  // 危险！
    }

    fun insecureRandomOperations() {
        val random = Random()

        // 危险：用于安全敏感上下文
        val token = random.nextInt()
        val sessionId = random.nextLong()
        val salt = random.nextInt()
        val password = random.nextInt()

        // 危险：加密相关
        val iv = ByteArray(16)
        random.nextBytes(iv)
    }

    fun secureRandomOperations() {
        val secureRandom = java.security.SecureRandom()
        val token = secureRandom.nextInt()
        val iv = ByteArray(16)
        secureRandom.nextBytes(iv)
    }

    fun dangerousRegex() {
        // 危险：可能导致灾难性回溯的正则表达式
        val regex1 = /"(a+)+".toRegex()
        val regex2 = "(a+)+$".toRegex()
        val regex3 = "([a-zA-Z]+)*".toRegex()

        // 测试用恶意输入
        val malicious = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa!"
        regex1.matches(malicious)  // 可能导致CPU满载
    }

    fun resourceLeakExamples(file: File) {
        // 危险：流未关闭
        val inputStream = FileInputStream(file)
        val data = inputStream.read()

        // 危险：未使用 use
        val reader = BufferedReader(FileReader(file))
        reader.readLine()

        // 危险：Socket未关闭
        val socket = Socket("api.example.com", 443)

        // 危险：数据库连接未关闭
        val connection: Connection? = null
        val stmt = connection?.createStatement()
    }

    fun safeResourceHandling(file: File) {
        FileInputStream(file).use { stream ->
            val data = stream.read()
        }
    }
}
