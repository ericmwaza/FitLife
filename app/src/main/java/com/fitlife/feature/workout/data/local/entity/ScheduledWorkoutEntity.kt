package com.fitlife.feature.workout.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "scheduled_workouts",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["scheduledDate"]),
        Index(value = ["workoutId"])
    ]
)
data class ScheduledWorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workoutId: Long,
    val scheduledDate: Long,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val notes: String? = null
)

data class ScheduledWorkoutWithWorkout(
    @Embedded val scheduledWorkout: ScheduledWorkoutEntity,
    @Relation(
        parentColumn = "workoutId",
        entityColumn = "id"
    )
    val workout: WorkoutEntity
)
