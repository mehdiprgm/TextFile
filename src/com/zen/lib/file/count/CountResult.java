package com.zen.lib.file.count;

/**
 * Represents statistical information about a text file.
 *
 * @param lines the total number of lines
 * @param emptyLines the number of empty lines
 * @param words the total number of words
 * @param characters the total number of characters
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @since 25
 * @version 1.0
 */
public record CountResult(Long lines, Long emptyLines, Long words, Long characters) {
}