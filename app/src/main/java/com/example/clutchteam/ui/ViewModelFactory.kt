package com.example.clutchteam.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Pembuat ViewModel sederhana: simpleFactory { LoginViewModel(repo) } */
fun <VM : ViewModel> simpleFactory(create: () -> VM): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = create() as T
    }
