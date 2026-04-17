package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.utils.PatternUtils
import org.junit.Assert.*
import org.junit.Test

class PatternUtilsTest {
    
    @Test
    fun `containsChinese detects Chinese characters`() {
        assertTrue(PatternUtils.containsChinese("这是中文"))
        assertTrue(PatternUtils.containsChinese("Hello 世界"))
        assertFalse(PatternUtils.containsChinese("Hello World"))
        assertFalse(PatternUtils.containsChinese(""))
    }
    
    @Test
    fun `extractChinese extracts Chinese text`() {
        val result = PatternUtils.extractChinese("Hello 世界 and 你好")
        assertEquals(2, result.size)
        assertEquals("世界", result[0])
        assertEquals("你好", result[1])
    }
    
    @Test
    fun `isSensitiveVariableName detects sensitive names`() {
        assertTrue(PatternUtils.isSensitiveVariableName("password"))
        assertTrue(PatternUtils.isSensitiveVariableName("userPassword"))
        assertTrue(PatternUtils.isSensitiveVariableName("API_KEY"))
        assertTrue(PatternUtils.isSensitiveVariableName("secretToken"))
        assertFalse(PatternUtils.isSensitiveVariableName("username"))
        assertFalse(PatternUtils.isSensitiveVariableName("email"))
    }
    
    @Test
    fun `looksLikeSql detects SQL keywords`() {
        assertTrue(PatternUtils.looksLikeSql("SELECT * FROM users"))
        assertTrue(PatternUtils.looksLikeSql("INSERT INTO table"))
        assertTrue(PatternUtils.looksLikeSql("DELETE FROM users WHERE id = 1"))
        assertFalse(PatternUtils.looksLikeSql("Hello World"))
        assertFalse(PatternUtils.looksLikeSql(""))
    }
    
    @Test
    fun `isDangerousRegex detects ReDoS patterns`() {
        assertTrue(PatternUtils.isDangerousRegex("(a+)+"))
        assertTrue(PatternUtils.isDangerousRegex("(a*)+"))
        assertTrue(PatternUtils.isDangerousRegex("(a|b)+"))
        assertFalse(PatternUtils.isDangerousRegex("a+"))
        assertFalse(PatternUtils.isDangerousRegex("[a-z]+"))
    }
    
    @Test
    fun `looksLikeCode detects commented code`() {
        assertTrue(PatternUtils.looksLikeCode("// val x = 5"))
        assertTrue(PatternUtils.looksLikeCode("// fun test() {}"))
        assertTrue(PatternUtils.looksLikeCode("// object.method()"))
        assertFalse(PatternUtils.looksLikeCode("// TODO: fix this"))
        assertFalse(PatternUtils.looksLikeCode("// This is a comment"))
    }
}
