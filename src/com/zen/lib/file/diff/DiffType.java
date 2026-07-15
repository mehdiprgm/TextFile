package com.zen.lib.file.diff;

/**
 * Defines the possible change types returned by a diff operation.
 *
 * <p>Each value shows how a line appears when two text files are compared.</p>
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public enum DiffType {
    EQUAL,
    INSERT,
    DELETE
}