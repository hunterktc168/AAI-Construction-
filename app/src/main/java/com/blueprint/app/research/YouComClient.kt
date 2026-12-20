package com.blueprint.app.research

data class ResearchResult(
    val query: String,
    val snippets: List<String>,
    val urls: List<String>,
)

interface YouComClient {
    suspend fun search(query: String): Result<ResearchResult>
}
