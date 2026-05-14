package com.example.kavyakanaja4.model

data class Poem(
    val id: String,
    val title: String,
    val poetId: String,
    val poetName: String,
    val preview: String,
    val fullPoem: String,
    val bhavartha: String,
    val audio: String,
    val background: String,
    val meanings: Map<String, String>,
    val tags: List<String>,
    val isPoemOfTheDay: Boolean
) {
    val body: String get() = fullPoem
}
