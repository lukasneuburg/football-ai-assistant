import type { Exercise } from '../types/exercise'

export async function getExercises(
    search?: string,
    tag?: string,
    category?: string
): Promise<Exercise[]> {
    const params = new URLSearchParams()

    if (search) {
        params.set('search', search)
    }

    if (tag) {
        params.set('tag', tag)
    }

    if (category) {
        params.set('category', category)
    }

    const query = params.toString()

    const response = await fetch(
        `/api/exercises${query ? `?${query}` : ''}`
    )

    if (!response.ok) {
        throw new Error(
            `Fehler beim Laden der Übungen: HTTP ${response.status}`
        )
    }

    return response.json()
}

export interface CreateExerciseRequest {
    title: string
    description: string | null
    setup: string | null
    coaching: string | null
    durationMinutes: number | null
    category: string
    tags: string[]
}

export async function createExercise(
    request: CreateExerciseRequest
): Promise<Exercise> {
    const response = await fetch('/api/exercises', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(request),
    })

    if (!response.ok) {
        throw new Error(
            `Fehler beim Speichern der Übung: HTTP ${response.status}`
        )
    }

    return response.json()
}

export interface UpdateExerciseRequest {
    title: string
    description: string | null
    setup: string | null
    coaching: string | null
    durationMinutes: number | null
    category: string
    tags: string[]
}

export async function getExercise(
    id: string
): Promise<Exercise> {
    const response = await fetch(`/api/exercises/${id}`)

    if (!response.ok) {
        throw new Error(
            `Fehler beim Laden der Übung: HTTP ${response.status}`
        )
    }

    return response.json()
}

export async function updateExercise(
    id: string,
    request: UpdateExerciseRequest
): Promise<Exercise> {
    const response = await fetch(`/api/exercises/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(request),
    })

    if (!response.ok) {
        throw new Error(
            `Fehler beim Aktualisieren der Übung: HTTP ${response.status}`
        )
    }

    return response.json()
}

export async function deleteExercise(
    id: string
): Promise<void> {
    const response = await fetch(`/api/exercises/${id}`, {
        method: 'DELETE',
    })

    if (!response.ok) {
        throw new Error(
            `Fehler beim Löschen der Übung: HTTP ${response.status}`
        )
    }
}

export async function getExerciseDrawing(
    exerciseId: string
): Promise<string | null> {
    const response = await fetch(
        `/api/exercises/${exerciseId}/drawing`
    )

    if (response.status === 404) {
        return null
    }

    if (!response.ok) {
        throw new Error(
            `Fehler beim Laden der Zeichnung: HTTP ${response.status}`
        )
    }

    const drawing = await response.json()

    return drawing.drawingJson
}

export async function saveExerciseDrawing(
    exerciseId: string,
    drawingJson: string
): Promise<void> {
    const response = await fetch(
        `/api/exercises/${exerciseId}/drawing`,
        {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                drawingJson,
            }),
        }
    )

    if (!response.ok) {
        throw new Error(
            `Fehler beim Speichern der Zeichnung: HTTP ${response.status}`
        )
    }
}

export async function deleteExerciseDrawing(
    exerciseId: string
): Promise<void> {
    const response = await fetch(
        `/api/exercises/${exerciseId}/drawing`,
        {
            method: 'DELETE',
        }
    )

    if (!response.ok) {
        throw new Error(
            `Fehler beim Löschen der Zeichnung: HTTP ${response.status}`
        )
    }
}