export interface Exercise {
    id: string
    title: string
    description: string | null
    setup: string | null
    coaching: string | null
    durationMinutes: number | null
    category: string
    tags: string[]
}