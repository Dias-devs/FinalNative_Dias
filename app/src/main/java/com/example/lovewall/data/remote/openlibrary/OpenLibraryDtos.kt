package com.example.lovewall.data.remote.openlibrary

import com.google.gson.annotations.SerializedName

data class OpenLibrarySearchResponseDto(
    @SerializedName("docs") val docs: List<BookDocDto> = emptyList(),
    @SerializedName("numFound") val numFound: Int = 0
)

data class BookDocDto(
    @SerializedName("key") val key: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("author_name") val authors: List<String>? = null,
    @SerializedName("cover_i") val coverId: Int? = null
)