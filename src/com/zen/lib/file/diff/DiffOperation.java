package com.zen.lib.file.diff;

/**
 * Represents a single result entry produced by a file diff operation.
 *
 * <p>Each instance describes the type of change and the related line content.</p>
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 21
 */
public record DiffOperation(DiffType type, String line) {
}