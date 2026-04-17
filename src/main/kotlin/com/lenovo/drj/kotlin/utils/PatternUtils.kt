package com.lenovo.drj.kotlin.utils

/**
 * Common patterns and constants for code analysis
 */
object PatternUtils {
    
    /**
     * Pattern to match Chinese characters
     */
    val CHINESE_PATTERN = Regex("[\\u4e00-\\u9fa5]+")
    
    /**
     * Variable names that suggest sensitive information
     */
    val SENSITIVE_VARIABLE_NAMES = listOf(
        "password", "passwd", "pwd", "secret", "apikey", "api_key", "apiKey",
        "token", "accesstoken", "access_token", "accessToken",
        "privatekey", "private_key", "privateKey",
        "secretkey", "secret_key", "secretKey",
        "credential", "credentials", "auth", "authorization",
        "connectionstring", "connection_string", "connectionString"
    )
    
    /**
     * Patterns that suggest SQL queries
     */
    val SQL_KEYWORDS = listOf(
        "SELECT", "INSERT", "UPDATE", "DELETE", "DROP", "CREATE",
        "ALTER", "TRUNCATE", "EXEC", "EXECUTE", "FROM", "WHERE"
    )
    
    /**
     * Closeable/AutoCloseable types that need proper disposal
     */
    val CLOSEABLE_TYPES = listOf(
        "FileInputStream", "FileOutputStream", "FileReader", "FileWriter",
        "BufferedReader", "BufferedWriter", "BufferedInputStream", "BufferedOutputStream",
        "InputStreamReader", "OutputStreamWriter",
        "Socket", "ServerSocket", "DatagramSocket",
        "Connection", "Statement", "PreparedStatement", "ResultSet",
        "HttpURLConnection", "URLConnection",
        "ZipInputStream", "ZipOutputStream", "GZIPInputStream", "GZIPOutputStream",
        "ObjectInputStream", "ObjectOutputStream",
        "RandomAccessFile", "PrintWriter", "PrintStream"
    )
    
    /**
     * Patterns that suggest dangerous regex (potential ReDoS)
     */
    val DANGEROUS_REGEX_PATTERNS = listOf(
        Regex("\\(.*\\+\\)\\+"),      // (a+)+
        Regex("\\(.*\\*\\)\\+"),      // (a*)+
        Regex("\\(.*\\+\\)\\*"),      // (a+)*
        Regex("\\(.*\\*\\)\\*"),      // (a*)*
        Regex("\\(.*\\|.*\\)\\+"),    // (a|b)+
        Regex("\\(.*\\|.*\\)\\*"),    // (a|b)*
    )
    
    /**
     * Checks if a variable name suggests sensitive data
     */
    fun isSensitiveVariableName(name: String): Boolean {
        val lowerName = name.lowercase()
        return SENSITIVE_VARIABLE_NAMES.any { lowerName.contains(it.lowercase()) }
    }
    
    /**
     * Checks if text looks like SQL
     */
    fun looksLikeSql(text: String): Boolean {
        val upperText = text.uppercase()
        return SQL_KEYWORDS.any { upperText.contains(it) }
    }
    
    /**
     * Checks if a regex pattern is potentially dangerous
     */
    fun isDangerousRegex(pattern: String): Boolean {
        return DANGEROUS_REGEX_PATTERNS.any { it.containsMatchIn(pattern) }
    }
    
    /**
     * Checks if text contains Chinese characters
     */
    fun containsChinese(text: String): Boolean {
        return CHINESE_PATTERN.containsMatchIn(text)
    }
    
    /**
     * Extracts Chinese text from a string
     */
    fun extractChinese(text: String): List<String> {
        return CHINESE_PATTERN.findAll(text).map { it.value }.toList()
    }
    
    /**
     * Checks if a comment looks like commented-out code
     */
    fun looksLikeCode(comment: String): Boolean {
        val trimmed = comment.trim()
            .removePrefix("//")
            .removePrefix("/*")
            .removeSuffix("*/")
            .trim()
        
        if (trimmed.isBlank()) return false
        
        val codeIndicators = listOf(
            Regex("^(val|var|fun|class|interface|object|if|when|for|while|return|import|package)\\s"),
            Regex("^\\w+\\s*=\\s*.+"),          // assignment
            Regex("^\\w+\\s*\\(.*\\)"),          // function call
            Regex("^\\w+\\.\\w+"),               // method call
            Regex("\\{\\s*$"),                   // opening brace
            Regex("^\\}\\s*$"),                  // closing brace
            Regex("^//\\s*(TODO|FIXME|HACK)"),   // special comments (not code)
        )
        
        val notCodeIndicators = listOf(
            Regex("^(TODO|FIXME|HACK|NOTE|XXX|REVIEW):", RegexOption.IGNORE_CASE),
            Regex("^\\w+\\s+\\w+\\s+\\w+"),      // natural language sentence
        )
        
        if (notCodeIndicators.any { it.containsMatchIn(trimmed) }) {
            return false
        }
        
        return codeIndicators.take(codeIndicators.size - 1).any { it.containsMatchIn(trimmed) }
    }
}
