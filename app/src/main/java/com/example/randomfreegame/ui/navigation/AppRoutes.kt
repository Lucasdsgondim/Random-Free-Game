package com.example.randomfreegame.ui.navigation

object AppRoutes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val BROWSE = "browse"
    const val DETAILS = "game/{id}"
    const val ABOUT = "about"

    fun details(id: Int) = "game/$id"
}
