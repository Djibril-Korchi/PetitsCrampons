package com.example.coachfootjeune.data.local.match

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: String,
    val date: String,
    val adversaire: String,
    val format: String,
    val scoreEquipe: Int,
    val scoreAdversaire: Int,
)
