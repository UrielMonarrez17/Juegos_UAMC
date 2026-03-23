package com.example.juegos_uamc

sealed class Screen(val route:String) {
    object Home: Screen("home");
    object Buscaminas: Screen("buscaminas");
    object EncuentraTopo: Screen("encuentraTopo");
}