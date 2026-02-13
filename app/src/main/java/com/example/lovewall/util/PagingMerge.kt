package com.example.lovewall.util

object PagingMerge {
    fun <T, K> appendDistinct(old: List<T>, new: List<T>, key: (T) -> K): List<T> {
        val seen = HashSet<K>(old.size + new.size)
        val out = ArrayList<T>(old.size + new.size)
        for (item in old) {
            val k = key(item)
            if (seen.add(k)) out.add(item)
        }
        for (item in new) {
            val k = key(item)
            if (seen.add(k)) out.add(item)
        }
        return out
    }
}