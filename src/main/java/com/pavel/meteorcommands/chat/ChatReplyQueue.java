package com.pavel.meteorcommands.chat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Thread-safe queue of chat lines waiting to be sent to the server.
 * Reply text is split into server-safe lines (chat messages are limited to 256 characters).
 */
public class ChatReplyQueue {
    /** Upper bound of buffered lines, prevents an unbounded backlog if replies pile up. */
    public static final int MAX_LINES = 60;

    private final Deque<String> lines = new ArrayDeque<>();

    /** Splits {@code text} into lines of at most {@code maxLineLength} characters and appends them. */
    public synchronized void add(String text, int maxLineLength) {
        List<String> split = split(text, maxLineLength);
        for (String line : split) {
            if (lines.size() >= MAX_LINES) break;
            lines.addLast(line);
        }
    }

    public synchronized String poll() {
        return lines.pollFirst();
    }

    public synchronized boolean isEmpty() {
        return lines.isEmpty();
    }

    public synchronized int size() {
        return lines.size();
    }

    public synchronized void clear() {
        lines.clear();
    }

    /** Splits on newlines first, then hard-wraps long lines, preferring word boundaries. */
    public static List<String> split(String text, int maxLineLength) {
        List<String> result = new ArrayList<>();
        if (text == null) return result;

        int limit = Math.max(10, maxLineLength);

        for (String rawLine : text.split("\r?\n")) {
            String line = rawLine.strip();
            if (line.isEmpty()) continue;

            while (line.length() > limit) {
                int cut = line.lastIndexOf(' ', limit);
                if (cut < limit / 2) cut = limit;

                result.add(line.substring(0, cut).strip());
                line = line.substring(cut).strip();
            }

            if (!line.isEmpty()) result.add(line);
        }

        return result;
    }
}
