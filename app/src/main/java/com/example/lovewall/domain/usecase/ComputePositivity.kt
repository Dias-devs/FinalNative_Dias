package com.example.lovewall.domain.usecase

class ComputePositivity {
    fun score(likeCount: Int, createdAt: Long, now: Long): Int {
        val ageHours = ((now - createdAt).coerceAtLeast(0L) / (1000L * 60L * 60L)).toInt()
        val recencyBoost = (48 - ageHours).coerceIn(0, 48) // newer => bigger
        return likeCount * 2 + recencyBoost
    }
}