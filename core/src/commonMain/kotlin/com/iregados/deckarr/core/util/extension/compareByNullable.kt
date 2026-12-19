package com.iregados.deckarr.core.util.extension

fun <T, K : Comparable<K>> compareByNullable(
    ascending: Boolean,
    selector: (T) -> K?,
): Comparator<T> = Comparator { a, b ->
    val av = selector(a)
    val bv = selector(b)
    when {
        av == null && bv == null -> 0
        av == null -> 1
        bv == null -> -1
        ascending -> av.compareTo(bv)
        else -> bv.compareTo(av)
    }
}
