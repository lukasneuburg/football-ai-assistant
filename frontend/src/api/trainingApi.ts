import type {
    Training,
    TrainingDetails,
} from '../types/training'

export async function getTrainings(): Promise<Training[]> {
    const response = await fetch('/api/trainings')

    if (!response.ok) {
        throw new Error(
            `Fehler beim Laden der Trainings: HTTP ${response.status}`
        )
    }

    return response.json()
}

export async function getTraining(
    id: string
): Promise<TrainingDetails> {
    const response = await fetch(`/api/trainings/${id}`)

    if (!response.ok) {
        throw new Error(
            `Fehler beim Laden des Trainings: HTTP ${response.status}`
        )
    }

    return response.json()
}

export interface UpdateTrainingRequest {
    date: string
    title: string | null
    notes: string | null
}

export async function deleteTraining(id: string): Promise<void> {
    const response = await fetch(`/api/trainings/${id}`, {
        method: 'DELETE',
    })

    if (!response.ok) {
        throw new Error(`Fehler beim Löschen des Trainings: HTTP ${response.status}`)
    }
}

export async function updateTraining(
    id: string,
    request: UpdateTrainingRequest
): Promise<Training> {
    const response = await fetch(`/api/trainings/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(request),
    })

    if (!response.ok) {
        throw new Error(
            `Fehler beim Aktualisieren des Trainings: HTTP ${response.status}`
        )
    }

    return response.json()
}

export interface AddExerciseRequest {
    exerciseId: string
    position: number
    notes: string | null
}

export async function addExerciseToTraining(
    trainingId: string,
    request: AddExerciseRequest
): Promise<void> {
    const response = await fetch(
        `/api/trainings/${trainingId}/exercises`,
        {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(request),
        }
    )

    if (!response.ok) {
        throw new Error(
            `Fehler beim Hinzufügen der Übung: HTTP ${response.status}`
        )
    }
}

export interface CreateTrainingRequest {
    date: string
    title: string | null
    notes: string | null
}

export async function createTraining(
    request: CreateTrainingRequest
): Promise<Training> {
    const response = await fetch('/api/trainings', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(request),
    })

    if (!response.ok) {
        throw new Error(
            `Fehler beim Speichern des Trainings: HTTP ${response.status}`
        )
    }

    return response.json()
}

export async function removeExerciseFromTraining(
    trainingId: string,
    exerciseId: string
): Promise<void> {
    const response = await fetch(
        `/api/trainings/${trainingId}/exercises/${exerciseId}`,
        {
            method: 'DELETE',
        }
    )

    if (!response.ok) {
        throw new Error(
            `Fehler beim Entfernen der Übung: HTTP ${response.status}`
        )
    }
}

export interface UpdateTrainingExerciseRequest {
    position: number
    notes: string | null
}

export async function updateTrainingExercise(
    trainingId: string,
    exerciseId: string,
    request: UpdateTrainingExerciseRequest
): Promise<void> {
    const response = await fetch(
        `/api/trainings/${trainingId}/exercises/${exerciseId}`,
        {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(request),
        }
    )

    if (!response.ok) {
        throw new Error(
            `Fehler beim Aktualisieren der Übung: HTTP ${response.status}`
        )
    }
}