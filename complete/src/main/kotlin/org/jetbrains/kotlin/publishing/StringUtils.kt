package org.jetbrains.kotlin.publishing

/**
 * Utility functions for common string operations.
 */
object StringUtils {
    /**
     * Returns a string with the first character in uppercase and the rest in lowercase.
     *
     * @param input the string to capitalize
     * @return the capitalized string, or an empty string if input is empty
     */
    fun capitalize(input: String): String {
        if (input.isEmpty()) return ""
        return input.lowercase().replaceFirstChar { it.uppercase() }
    }

    /**
     * Returns the reversed string.
     *
     * @param input the string to reverse
     * @return the reversed string
     */
    fun reverse(input: String): String = input.reversed()

    /**
     * Checks if a string is a palindrome.
     *
     * @param input the string to check
     * @return true if the string reads the same forwards and backwards
     */
    fun isPalindrome(input: String): Boolean = input == input.reversed()
}
