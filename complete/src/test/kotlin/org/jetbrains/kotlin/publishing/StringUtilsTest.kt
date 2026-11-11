package org.jetbrains.kotlin.publishing

import kotlin.test.Test
import kotlin.test.assertEquals

class StringUtilsTest {
    @Test
    fun `capitalize returns string with first letter uppercase`() {
        assertEquals("Hello", StringUtils.capitalize("hello"))
        assertEquals("World", StringUtils.capitalize("WORLD"))
        assertEquals("", StringUtils.capitalize(""))
    }

    @Test
    fun `reverse returns reversed string`() {
        assertEquals("olleh", StringUtils.reverse("hello"))
        assertEquals("", StringUtils.reverse(""))
        assertEquals("a", StringUtils.reverse("a"))
    }

    @Test
    fun `isPalindrome returns true for palindromes`() {
        assertEquals(true, StringUtils.isPalindrome("racecar"))
        assertEquals(true, StringUtils.isPalindrome(""))
        assertEquals(false, StringUtils.isPalindrome("hello"))
        assertEquals(true, StringUtils.isPalindrome("A"))
    }
}
