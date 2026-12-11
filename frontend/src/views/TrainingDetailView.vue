<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  addExerciseToTraining,
  deleteTraining,
  getTraining,
  removeExerciseFromTraining,
  updateTrainingExercise,
} from '../api/trainingApi'
import type { TrainingDetails } from '../types/training'
import { getExercises } from '../api/exerciseApi'
import type { Exercise } from '../types/exercise'

const route = useRoute()
const router = useRouter()

const training = ref<TrainingDetails | null>(null)
const loading = ref(true)
const error = ref<string | null>(null)

const exercises = ref<Exercise[]>([])
const selectedExerciseId = ref('')
const exerciseNotes = ref('')
const addingExercise = ref(false)

const exerciseSearch = ref('')
const exerciseCategory = ref('')
const exerciseTag = ref('')

const categories = [
  { value: 'AUFWÄRMEN', label: 'Aufwärmen' },
  { value: 'TECHNIK', label: 'Technik' },
  { value: 'KOORDINATION', label: 'Koordination' },
  { value: 'PASSEN', label: 'Passen' },
  { value: 'TORSCHUSS', label: 'Torschuss' },
  { value: 'ZWEIKAMPF', label: 'Zweikampf' },
  { value: 'SPIELFORM', label: 'Spielform' },
  { value: 'SONSTIGE', label: 'Sonstige' },
]

const filteredExercises = computed(() => {
  const search = exerciseSearch.value.trim().toLowerCase()
  const tag = exerciseTag.value.trim().toLowerCase()

  return exercises.value.filter(exercise => {
    const matchesSearch =
        !search ||
        exercise.title.toLowerCase().includes(search) ||
        exercise.description?.toLowerCase().includes(search)

    const matchesCategory =
        !exerciseCategory.value ||
        exercise.category === exerciseCategory.value

    const matchesTag =
        !tag ||
        exercise.tags.some(item =>
            item.toLowerCase().includes(tag)
        )

    return matchesSearch && matchesCategory && matchesTag
  })
})

function getCategoryLabel(value: string): string {
  return (
      categories.find(category => category.value === value)?.label ??
      value
  )
}

async function loadTraining() {
  loading.value = true
  error.value = null

  try {
    training.value = await getTraining(
        route.params.id as string
    )
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Unbekannter Fehler'
  } finally {
    loading.value = false
  }
}

async function loadExercises() {
  try {
    exercises.value = await getExercises()
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Laden der Übungen'
  }
}

onMounted(async () => {
  await loadTraining()
  await loadExercises()
})

async function addExercise() {
  if (!training.value || !selectedExerciseId.value) {
    return
  }

  addingExercise.value = true
  error.value = null

  try {
    const nextPosition =
        training.value.exercises.length + 1

    await addExerciseToTraining(
        training.value.id,
        {
          exerciseId: selectedExerciseId.value,
          position: nextPosition,
          notes: exerciseNotes.value || null,
        }
    )

    selectedExerciseId.value = ''
    exerciseNotes.value = ''

    await loadTraining()
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Hinzufügen der Übung'
  } finally {
    addingExercise.value = false
  }
}

async function removeExercise(
    exerciseId: string,
    title: string
) {
  const confirmed = window.confirm(
      `Möchtest du "${title}" aus diesem Training entfernen?`
  )

  if (!confirmed) {
    return
  }

  error.value = null

  try {
    await removeExerciseFromTraining(
        route.params.id as string,
        exerciseId
    )

    await loadTraining()
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Entfernen der Übung'
  }
}

async function moveExercise(
    exerciseId: string,
    direction: number
) {
  if (!training.value) {
    return
  }

  const sortedExercises = training.value.exercises
      .slice()
      .sort((a, b) => a.position - b.position)

  const currentIndex = sortedExercises.findIndex(
      item => item.exercise.id === exerciseId
  )

  const newIndex = currentIndex + direction

  if (
      currentIndex === -1 ||
      newIndex < 0 ||
      newIndex >= sortedExercises.length
  ) {
    return
  }

  const current = sortedExercises[currentIndex]
  const target = sortedExercises[newIndex]

  if (!current || !target) {
    return
  }

  error.value = null

  try {
    await updateTrainingExercise(
        training.value.id,
        current.exercise.id,
        {
          position: target.position,
          notes: current.notes,
        }
    )

    await updateTrainingExercise(
        training.value.id,
        target.exercise.id,
        {
          position: current.position,
          notes: target.notes,
        }
    )

    await loadTraining()
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Verschieben der Übung'
  }
}

async function deleteCurrentTraining() {
  if (!training.value) {
    return
  }

  const confirmed = window.confirm(
      `Möchtest du das Training "${training.value.title || 'Training ohne Titel'}" wirklich löschen?`
  )

  if (!confirmed) {
    return
  }

  error.value = null

  try {
    await deleteTraining(training.value.id)

    router.push('/trainings')
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Löschen des Trainings'
  }
}
</script>

<template>
  <section>
    <!-- Laden -->
    <div
        v-if="loading"
        class="loading-state"
    >
      <div class="loading-icon">⚽</div>
      <p>Training wird geladen...</p>
    </div>

    <div
        v-else-if="training"
        class="training-page"
    >
      <!-- Kopfbereich -->
      <div class="training-header">
        <div class="header-main">
          <div class="training-icon">
            🏃
          </div>

          <div>
            <p class="training-date">
              {{
                new Date(
                    training.date + 'T00:00:00'
                ).toLocaleDateString(
                    'de-DE',
                    {
                      weekday: 'long',
                      day: '2-digit',
                      month: 'long',
                      year: 'numeric'
                    }
                )
              }}
            </p>

            <h2>
              {{ training.title || 'Training ohne Titel' }}
            </h2>

            <p
                v-if="training.notes"
                class="training-notes"
            >
              {{ training.notes }}
            </p>
          </div>
        </div>

        <div class="header-actions">
          <button
              class="secondary-button"
              @click="router.back()"
          >
            ← Zurück
          </button>

          <RouterLink
              :to="`/trainings/${training.id}/edit`"
              class="edit-button"
          >
            Bearbeiten
          </RouterLink>

          <button
              class="delete-training-button"
              @click="deleteCurrentTraining"
          >
            Löschen
          </button>
        </div>
      </div>

      <!-- Fehler -->
      <p
          v-if="error"
          class="error"
      >
        {{ error }}
      </p>

      <!-- Übungen -->
      <div class="section-header">
        <div>
          <h3>Übungen</h3>

          <p>
            {{ training.exercises.length }}
            {{
              training.exercises.length === 1
                  ? 'Übung'
                  : 'Übungen'
            }}
            im Training
          </p>
        </div>
      </div>

      <!-- Übung hinzufügen -->
      <div class="add-exercise-card">
        <div class="add-header">
          <div class="add-icon">
            +
          </div>

          <div>
            <h3>Übung hinzufügen</h3>

            <p>
              Wähle eine Übung aus deiner Datenbank.
            </p>
          </div>
        </div>

        <div class="add-form">

          <!-- Übungsauswahl -->
          <div class="exercise-selector">

            <!-- Filter -->
            <div class="exercise-filters">

              <input
                  v-model="exerciseSearch"
                  type="text"
                  placeholder="Übung suchen..."
                  class="exercise-search"
              />

              <select
                  v-model="exerciseCategory"
                  class="exercise-category"
              >
                <option value="">
                  Alle Kategorien
                </option>

                <option
                    v-for="category in categories"
                    :key="category.value"
                    :value="category.value"
                >
                  {{ category.label }}
                </option>
              </select>

              <input
                  v-model="exerciseTag"
                  type="text"
                  placeholder="Tag filtern..."
                  class="exercise-tag"
              />

            </div>

            <!-- Ergebnisse -->
            <div class="exercise-results">

              <button
                  v-for="exercise in filteredExercises"
                  :key="exercise.id"
                  type="button"
                  class="exercise-option"
                  :class="{
                  selected:
                    selectedExerciseId === exercise.id
                }"
                  @click="
                  selectedExerciseId = exercise.id
                "
              >
                <div class="exercise-option-main">

                  <span class="exercise-option-title">
                    {{ exercise.title }}
                  </span>

                  <span class="exercise-option-category">
                    {{ getCategoryLabel(exercise.category) }}
                  </span>

                </div>

                <div
                    v-if="exercise.tags.length"
                    class="exercise-option-tags"
                >
                  <span
                      v-for="tag in exercise.tags"
                      :key="tag"
                      class="tag"
                  >
                    {{ tag }}
                  </span>
                </div>
              </button>

              <div
                  v-if="filteredExercises.length === 0"
                  class="no-exercise-results"
              >
                Keine passenden Übungen gefunden.
              </div>

            </div>

          </div>

          <!-- Notiz -->
          <input
              v-model="exerciseNotes"
              type="text"
              placeholder="Notiz zur Übung (optional)"
          />

          <!-- Hinzufügen -->
          <button
              class="primary-button"
              :disabled="
              !selectedExerciseId || addingExercise
            "
              @click="addExercise"
          >
            {{
              addingExercise
                  ? 'Füge hinzu...'
                  : '+ Hinzufügen'
            }}
          </button>

        </div>
      </div>

      <!-- Keine Übungen -->
      <div
          v-if="training.exercises.length === 0"
          class="empty-state"
      >
        <div class="empty-icon">
          📋
        </div>

        <h3>
          Noch keine Übungen
        </h3>

        <p>
          Füge oben die ersten Übungen zu diesem Training hinzu.
        </p>
      </div>

      <!-- Übungsliste -->
      <div
          v-else
          class="exercise-list"
      >
        <article
            v-for="trainingExercise in training.exercises"
            :key="trainingExercise.exercise.id"
            class="exercise-card"
        >
          <!-- Position -->
          <div class="position">
            {{ trainingExercise.position }}
          </div>

          <!-- Inhalt -->
          <div class="exercise-content">
            <div class="exercise-title-row">
              <div>
                <span class="category">
                  {{ getCategoryLabel(trainingExercise.exercise.category) }}
                </span>

                <h4>
                  {{ trainingExercise.exercise.title }}
                </h4>
              </div>

              <span
                  v-if="trainingExercise.exercise.durationMinutes"
                  class="duration"
              >
                ⏱
                {{ trainingExercise.exercise.durationMinutes }}
                min
              </span>
            </div>

            <p
                v-if="trainingExercise.exercise.description"
                class="description"
            >
              {{ trainingExercise.exercise.description }}
            </p>

            <!-- Tags -->
            <div
                v-if="trainingExercise.exercise.tags.length"
                class="tags"
            >
              <span
                  v-for="tag in trainingExercise.exercise.tags"
                  :key="tag"
                  class="tag"
              >
                {{ tag }}
              </span>
            </div>

            <!-- Trainingsnotiz -->
            <div
                v-if="trainingExercise.notes"
                class="exercise-note"
            >
              <strong>Notiz:</strong>
              {{ trainingExercise.notes }}
            </div>

            <!-- Aktionen -->
            <div class="exercise-actions">
              <button
                  class="move-button"
                  :disabled="
                  trainingExercise.position === 1
                "
                  title="Nach oben"
                  @click="
                  moveExercise(
                    trainingExercise.exercise.id,
                    -1
                  )
                "
              >
                ↑
              </button>

              <button
                  class="move-button"
                  :disabled="
                  trainingExercise.position ===
                  training.exercises.length
                "
                  title="Nach unten"
                  @click="
                  moveExercise(
                    trainingExercise.exercise.id,
                    1
                  )
                "
              >
                ↓
              </button>

              <button
                  class="remove-button"
                  @click="
                  removeExercise(
                    trainingExercise.exercise.id,
                    trainingExercise.exercise.title
                  )
                "
              >
                Entfernen
              </button>
            </div>
          </div>
        </article>
      </div>
    </div>
  </section>
</template>

<style scoped>
/* ========================================
   Laden
   ======================================== */

.loading-state {
  padding: 4rem 2rem;

  text-align: center;

  color: #6b7280;
}

.loading-icon {
  font-size: 2.5rem;
}

.loading-state p {
  margin-top: 1rem;
}


/* ========================================
   Training Header
   ======================================== */

.training-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;

  gap: 2rem;

  padding: 1.5rem;

  margin-bottom: 2rem;

  background: white;

  border: 1px solid #e5e7eb;
  border-radius: 14px;

  box-shadow:
      0 2px 8px rgba(0, 0, 0, 0.04);
}

.header-main {
  display: flex;
  align-items: flex-start;

  gap: 1rem;

  min-width: 0;
}

.training-icon {
  display: flex;
  align-items: center;
  justify-content: center;

  flex-shrink: 0;

  width: 58px;
  height: 58px;

  border-radius: 12px;

  background: #eaf2ff;

  font-size: 1.8rem;
}

.training-date {
  margin: 0 0 0.3rem;

  color: #6b7280;

  font-size: 0.9rem;

  text-transform: capitalize;
}

.training-header h2 {
  margin: 0;

  color: #172033;

  font-size: 1.8rem;
}

.training-notes {
  margin: 0.75rem 0 0;

  color: #5f6877;

  line-height: 1.5;
}


/* ========================================
   Header Aktionen
   ======================================== */

.header-actions {
  display: flex;
  align-items: center;

  gap: 0.6rem;

  flex-shrink: 0;
}

.secondary-button,
.edit-button,
.delete-training-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;

  min-height: 42px;

  box-sizing: border-box;

  padding: 0 0.9rem;

  border-radius: 8px;

  font: inherit;
  font-weight: 600;

  cursor: pointer;

  text-decoration: none;
}

.secondary-button {
  border: 1px solid #d1d5db;

  background: white;
  color: #172033;
}

.secondary-button:hover {
  background: #f5f7fa;
}

.edit-button {
  border: 1px solid #2f80ed;

  background: #2f80ed;
  color: white;
}

.edit-button:hover {
  background: #256dcc;
}

.delete-training-button {
  border: 1px solid #f0b4b4;

  background: white;
  color: #c62828;
}

.delete-training-button:hover {
  background: #fff4f4;
}


/* ========================================
   Fehler
   ======================================== */

.error {
  margin-bottom: 1.5rem;

  padding: 0.9rem 1rem;

  border-radius: 8px;

  background: #fff4f4;
  color: #c62828;
}


/* ========================================
   Abschnittsüberschrift
   ======================================== */

.section-header {
  margin-bottom: 1rem;
}

.section-header h3 {
  margin: 0;

  color: #172033;

  font-size: 1.4rem;
}

.section-header p {
  margin: 0.3rem 0 0;

  color: #6b7280;

  font-size: 0.9rem;
}


/* ========================================
   Übung hinzufügen
   ======================================== */

.add-exercise-card {
  padding: 1.25rem;

  margin-bottom: 1.5rem;

  background: white;

  border: 1px solid #dbe7f8;
  border-radius: 12px;

  box-shadow:
      0 2px 8px rgba(0, 0, 0, 0.03);
}

.add-header {
  display: flex;
  align-items: center;

  gap: 0.75rem;

  margin-bottom: 1rem;
}

.add-icon {
  display: flex;
  align-items: center;
  justify-content: center;

  width: 38px;
  height: 38px;

  border-radius: 8px;

  background: #eaf2ff;
  color: #2f80ed;

  font-size: 1.4rem;
  font-weight: 600;
}

.add-header h3 {
  margin: 0;

  color: #172033;

  font-size: 1.05rem;
}

.add-header p {
  margin: 0.2rem 0 0;

  color: #6b7280;

  font-size: 0.85rem;
}

.add-form {
  display: flex;

  align-items: flex-start;

  gap: 0.75rem;
}


/* ========================================
   Übungsauswahl
   ======================================== */

.exercise-selector {
  flex: 1.5;
  min-width: 0;
}

.exercise-filters {
  display: grid;

  grid-template-columns: 2fr 1fr 1fr;

  gap: 0.6rem;

  margin-bottom: 0.6rem;
}

.exercise-filters input,
.exercise-filters select {
  box-sizing: border-box;

  width: 100%;
  height: 44px;

  padding: 0 0.9rem;

  border: 1px solid #d1d5db;
  border-radius: 8px;

  background: white;
  color: #172033;

  font: inherit;
  outline: none;
}

.exercise-filters input:focus,
.exercise-filters select:focus {
  border-color: #2f80ed;

  box-shadow:
      0 0 0 3px rgba(47, 128, 237, 0.1);
}


/* Ergebnisliste */

.exercise-results {
  max-height: 260px;

  overflow-y: auto;

  border: 1px solid #e5e7eb;
  border-radius: 8px;

  background: white;
}


/* Einzelne Übung */

.exercise-option {
  display: block;

  width: 100%;

  padding: 0.75rem 0.9rem;

  border: none;
  border-bottom: 1px solid #f0f2f5;

  background: white;

  color: #172033;

  text-align: left;

  cursor: pointer;
}

.exercise-option:last-child {
  border-bottom: none;
}

.exercise-option:hover {
  background: #f5f8fd;
}

.exercise-option.selected {
  background: #eaf2ff;

  box-shadow:
      inset 3px 0 0 #2f80ed;
}


/* Übungstitel */

.exercise-option-main {
  display: flex;

  align-items: center;

  justify-content: space-between;

  gap: 1rem;
}

.exercise-option-title {
  font-weight: 600;
}

.exercise-option-category {
  flex-shrink: 0;

  padding: 0.2rem 0.5rem;

  border-radius: 999px;

  background: #f0f2f5;
  color: #6b7280;

  font-size: 0.75rem;
}


/* Tags */

.exercise-option-tags {
  display: flex;

  flex-wrap: wrap;

  gap: 0.3rem;

  margin-top: 0.4rem;
}


/* Keine Ergebnisse */

.no-exercise-results {
  padding: 1.5rem;

  color: #6b7280;

  text-align: center;

  font-size: 0.9rem;
}


/* ========================================
   Notiz + Button
   ======================================== */

.add-form > input {
  flex: 1;

  min-width: 180px;

  box-sizing: border-box;

  height: 44px;

  padding: 0 0.9rem;

  border: 1px solid #d1d5db;
  border-radius: 8px;

  background: white;

  color: #172033;

  font: inherit;

  outline: none;
}

.add-form > input:focus {
  border-color: #2f80ed;

  box-shadow:
      0 0 0 3px rgba(47, 128, 237, 0.1);
}

.primary-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;

  flex-shrink: 0;

  min-height: 44px;

  padding: 0 1.1rem;

  border: none;
  border-radius: 8px;

  background: #2f80ed;
  color: white;

  font: inherit;
  font-weight: 600;

  cursor: pointer;
}

.primary-button:hover {
  background: #256dcc;
}

.primary-button:disabled {
  opacity: 0.5;

  cursor: default;
}


/* ========================================
   Übungsliste
   ======================================== */

.exercise-list {
  display: grid;

  gap: 1rem;
}


/* ========================================
   Übungskarte
   ======================================== */

.exercise-card {
  display: flex;

  gap: 1rem;

  padding: 1.25rem;

  background: white;

  border: 1px solid #e5e7eb;
  border-radius: 12px;

  box-shadow:
      0 2px 8px rgba(0, 0, 0, 0.04);

  transition:
      transform 0.15s ease,
      box-shadow 0.15s ease;
}

.exercise-card:hover {
  transform: translateY(-1px);

  box-shadow:
      0 6px 16px rgba(0, 0, 0, 0.07);
}


/* ========================================
   Positionsnummer
   ======================================== */

.position {
  display: flex;
  align-items: center;
  justify-content: center;

  flex-shrink: 0;

  width: 44px;
  height: 44px;

  border-radius: 50%;

  background: #172033;
  color: white;

  font-size: 1.1rem;
  font-weight: 700;
}


/* ========================================
   Übungsinhalt
   ======================================== */

.exercise-content {
  flex: 1;

  min-width: 0;
}

.exercise-title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;

  gap: 1rem;
}

.exercise-content h4 {
  margin: 0.4rem 0 0;

  color: #172033;

  font-size: 1.2rem;
}

.category {
  display: inline-block;

  padding: 0.25rem 0.55rem;

  border-radius: 999px;

  background: #eaf2ff;
  color: #256dcc;

  font-size: 0.75rem;
  font-weight: 600;
}

.duration {
  flex-shrink: 0;

  color: #6b7280;

  font-size: 0.85rem;
}

.description {
  margin: 0.75rem 0 0;

  color: #5f6877;

  line-height: 1.5;
}


/* ========================================
   Tags
   ======================================== */

.tags {
  display: flex;

  flex-wrap: wrap;

  gap: 0.4rem;

  margin-top: 0.85rem;
}

.tag {
  padding: 0.3rem 0.55rem;

  border-radius: 6px;

  background: #f0f2f5;
  color: #555e6d;

  font-size: 0.78rem;
}


/* ========================================
   Übungsnotiz
   ======================================== */

.exercise-note {
  margin-top: 0.85rem;

  padding: 0.65rem 0.8rem;

  border-left: 3px solid #2f80ed;

  background: #f5f8fd;

  color: #555e6d;

  font-size: 0.9rem;
}

.exercise-note strong {
  color: #172033;
}


/* ========================================
   Übungsaktionen
   ======================================== */

.exercise-actions {
  display: flex;

  align-items: center;

  gap: 0.5rem;

  margin-top: 1rem;
}

.move-button {
  display: flex;
  align-items: center;
  justify-content: center;

  width: 38px;
  height: 36px;

  border: 1px solid #d1d5db;
  border-radius: 7px;

  background: white;
  color: #172033;

  font-size: 1.1rem;

  cursor: pointer;
}

.move-button:hover:not(:disabled) {
  background: #f5f7fa;
}

.move-button:disabled {
  opacity: 0.35;

  cursor: default;
}

.remove-button {
  margin-left: auto;

  min-height: 36px;

  padding: 0 0.8rem;

  border: 1px solid #f0b4b4;
  border-radius: 7px;

  background: white;
  color: #c62828;

  font: inherit;
  font-size: 0.85rem;
  font-weight: 600;

  cursor: pointer;
}

.remove-button:hover {
  background: #fff4f4;
}


/* ========================================
   Leer
   ======================================== */

.empty-state {
  padding: 4rem 2rem;

  text-align: center;

  background: white;

  border: 1px dashed #d1d5db;
  border-radius: 12px;
}

.empty-icon {
  font-size: 3rem;
}

.empty-state h3 {
  margin: 1rem 0 0.5rem;

  color: #172033;
}

.empty-state p {
  margin: 0;

  color: #6b7280;
}


/* ========================================
   Mobile
   ======================================== */

@media (max-width: 800px) {
  .training-header {
    flex-direction: column;
  }

  .header-actions {
    width: 100%;
  }

  .header-actions > * {
    flex: 1;
  }

  .add-form {
    flex-direction: column;
  }

  .exercise-selector {
    width: 100%;
  }

  .exercise-filters {
    grid-template-columns: 1fr;
  }

  .add-form > input,
  .add-form button {
    width: 100%;
    flex: none;
  }
}

@media (max-width: 600px) {
  .training-header {
    padding: 1rem;
  }

  .header-main {
    gap: 0.75rem;
  }

  .training-icon {
    width: 48px;
    height: 48px;
  }

  .training-header h2 {
    font-size: 1.4rem;
  }

  .header-actions {
    flex-wrap: wrap;
  }

  .header-actions > * {
    flex: 1 1 calc(50% - 0.5rem);
  }

  .exercise-card {
    gap: 0.75rem;

    padding: 1rem;
  }

  .position {
    width: 38px;
    height: 38px;

    font-size: 1rem;
  }

  .exercise-title-row {
    flex-direction: column;

    gap: 0.4rem;
  }

  .exercise-actions {
    flex-wrap: wrap;
  }

  .remove-button {
    margin-left: 0;
  }

  .exercise-option-main {
    align-items: flex-start;

    flex-direction: column;

    gap: 0.3rem;
  }
}
</style>