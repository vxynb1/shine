package dev.shineclient.network;

public record ChatMessage(
        String sender,
        String recipient,
        String body,
        long timestampMillis
) {}
