package com.nyp.scaffoldingapp.ui.data

// One friend shown on the Friends tab
data class Friend(
    val id: Int,
    val name: String,
    val email: String,
    val city: String,
    val points: Int = 0   // friends added by hand start with 0
)