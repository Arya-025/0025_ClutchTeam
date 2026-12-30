package com.example.clutchteam.data.remote

/** Data jika berhasil, null jika gagal */
fun <T> ApiResult<T>.dataOrNull(): T? = (this as? ApiResult.Success)?.data

/** Pesan kesalahan jika gagal, null jika berhasil */
fun <T> ApiResult<T>.errorOrNull(): String? = (this as? ApiResult.Failure)?.message

fun <T> ApiResult<T>.isSuccess(): Boolean = this is ApiResult.Success
