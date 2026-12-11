import type { Exercise } from './exercise'

export interface Training {
    id: string
    date: string
    title: string | null
    notes: string | null
}

export interface TrainingExerciseDetails {
    position: number
    notes: string | null
    exercise: Exercise
}

export interface TrainingDetails {
    id: string
    date: string
    title: string | null
    notes: string | null
    exercises: TrainingExerciseDetails[]
}