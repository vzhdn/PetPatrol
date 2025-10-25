package com.bignerdranch.android.petPatrol

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID
@Entity
data class Pet(
    @PrimaryKey val id: UUID, // UUID generate automatically
    val title: String,  // Title entered by user when creating sighting
    val address: String, // Address entered by user when creating sighting
    val date: Date, // Date automatically set when creates sighting
    val species: Int = 0, // Species set by selecting between 4 options (dog, cat, bird, other) when creates sighting,
    val status: Int = 0, // Status represented by int value 0-2 where 0= seen; 1=found; 2=returned; defined when user creates sighting
    val breed: String = "", // Breed entered by user when creating sighting
    val colour: String = "", // ^^^
    val photoFileName: String? = null, // Sighting photo name
    var lon: Double = 0.0, // Longitude used for GPS/map function
    var lat: Double = 0.0, // Latitude used for GPS/map function
)
