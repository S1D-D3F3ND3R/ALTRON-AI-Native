package com.altron.ai.memory

/**
 * Phase 4 Memory OS Contract (Extract-Cognify-Load + EmbeddingGemma 2).
 * Interface defined in Phase 1 so upper modules stay decoupled from storage internals.
 */
data class MemoryFact(
    val id: String,
    val subject: String,
    val relation: String,
    val value: String,
    val confidence: Float = 1.0f
)

interface MemoryEngineContract {
    suspend fun remember(fact: MemoryFact)
    suspend fun recall(query: String, limit: Int = 5): List<MemoryFact>
    suspend fun improve(factId: String, correction: String)
    suspend fun forget(factId: String)
}
