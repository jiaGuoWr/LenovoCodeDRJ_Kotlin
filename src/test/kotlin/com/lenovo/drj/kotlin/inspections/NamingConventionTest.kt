package com.lenovo.drj.kotlin.inspections

import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection.Companion.isCamelCase
import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection.Companion.isPascalCase
import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection.Companion.isScreamingSnakeCase
import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection.Companion.toCamelCase
import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection.Companion.toPascalCase
import com.lenovo.drj.kotlin.inspections.naming.NamingConventionInspection.Companion.toScreamingSnakeCase
import org.junit.Assert.*
import org.junit.Test

class NamingConventionTest {
    
    @Test
    fun `isPascalCase validates correctly`() {
        assertTrue(isPascalCase("MyClass"))
        assertTrue(isPascalCase("UserService"))
        assertTrue(isPascalCase("HttpRequest"))
        assertFalse(isPascalCase("myClass"))
        assertFalse(isPascalCase("my_class"))
        assertFalse(isPascalCase("MYCLASS"))
    }
    
    @Test
    fun `isCamelCase validates correctly`() {
        assertTrue(isCamelCase("myVariable"))
        assertTrue(isCamelCase("getUserName"))
        assertTrue(isCamelCase("httpClient"))
        assertFalse(isCamelCase("MyVariable"))
        assertFalse(isCamelCase("my_variable"))
        assertFalse(isCamelCase("MYVARIABLE"))
    }
    
    @Test
    fun `isScreamingSnakeCase validates correctly`() {
        assertTrue(isScreamingSnakeCase("MAX_SIZE"))
        assertTrue(isScreamingSnakeCase("DEFAULT_TIMEOUT"))
        assertTrue(isScreamingSnakeCase("API_KEY"))
        assertFalse(isScreamingSnakeCase("maxSize"))
        assertFalse(isScreamingSnakeCase("MaxSize"))
        assertFalse(isScreamingSnakeCase("max_size"))
    }
    
    @Test
    fun `toPascalCase converts correctly`() {
        assertEquals("MyClass", toPascalCase("my_class"))
        assertEquals("UserService", toPascalCase("user_service"))
        assertEquals("HttpRequest", toPascalCase("http-request"))
    }
    
    @Test
    fun `toCamelCase converts correctly`() {
        assertEquals("myClass", toCamelCase("my_class"))
        assertEquals("userService", toCamelCase("user_service"))
        assertEquals("httpRequest", toCamelCase("http-request"))
    }
    
    @Test
    fun `toScreamingSnakeCase converts correctly`() {
        assertEquals("MY_CLASS", toScreamingSnakeCase("MyClass"))
        assertEquals("USER_SERVICE", toScreamingSnakeCase("userService"))
        assertEquals("HTTP_REQUEST", toScreamingSnakeCase("httpRequest"))
    }
}
