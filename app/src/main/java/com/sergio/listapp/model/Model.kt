package com.sergio.listapp.model

data class AliasRequest(
    val url: String
)

data class AliasResponse(
    val alias: String,
    val _links: Links
)

data class Links(
    val self: String,
    val short: String
)

// Domain model for our UI List
data class ShortenedLink(
    val original: String,
    val short: String,
    val alias: String
)