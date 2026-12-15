package com.prismcrew.prismPortal.states

enum class Screen {
    Login,
    Register,
    Dashboard
}

data class AnnouncementItem(
    val tag: String,
    val title: String,
    val content: String,
    val date: String
)
