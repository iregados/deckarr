package com.iregados.deckarr.core.util.dto

data class SortSelection<T : SortOption>(
    val option: T,
    val ascending: Boolean = option.defaultAscending,
) {
    fun select(next: T): SortSelection<T> =
        if (option == next) {
            copy(ascending = !ascending)
        } else {
            SortSelection(option = next, ascending = next.defaultAscending)
        }
}
