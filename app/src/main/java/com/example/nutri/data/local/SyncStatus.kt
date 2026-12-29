package com.example.nutri.data.local

/**
 * Tracks whether a local Room record has been uploaded to Cloud Firestore.
 *
 * Local edits always start as [PENDING]. WorkManager flips them to [SYNCED]
 * after an idempotent Firestore write succeeds, or [FAILED] when a retryable
 * or permanent error needs attention.
 */
enum class SyncStatus {
    PENDING,
    SYNCED,
    FAILED
}
