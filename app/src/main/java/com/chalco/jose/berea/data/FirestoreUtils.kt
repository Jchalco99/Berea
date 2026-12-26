package com.chalco.jose.berea.data

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.Normalizer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result -> cont.resume(result) }
    addOnFailureListener { exception -> cont.resumeWithException(exception) }
    addOnCanceledListener { cont.cancel() }
}

fun normalizarClaveRespuesta(texto: String): String {
    val sinAcentos = Normalizer.normalize(texto.lowercase().trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    var limpio = sinAcentos
    val prefijo = Regex("^(?:a|de|en|el|la|los|las|un|una|san)\\s+")
    while (prefijo.containsMatchIn(limpio)) {
        val siguiente = limpio.replace(prefijo, "")
        if (siguiente.isBlank()) break
        limpio = siguiente
    }
    return limpio.replace(Regex("[^a-z0-9]+"), "_").trim('_')
}
