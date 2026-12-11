<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { deleteExercise, getExercises } from '../api/exerciseApi'
import type { Exercise } from '../types/exercise'

const exercises = ref<Exercise[]>([])
const search = ref('')
const tag = ref('')
const category = ref('')
const loading = ref(false)
const error = ref<string | null>(null)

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

function categoryLabel(value: string): string {
  return (
      categories.find(category => category.value === value)?.label ??
      value
  )
}

async function loadExercises() {
  loading.value = true
  error.value = null

  try {
    exercises.value = await getExercises(
        search.value || undefined,
        tag.value || undefined,
        category.value || undefined
    )
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Laden der Übungen'
  } finally {
    loading.value = false
  }
}

async function removeExercise(id: string, title: string) {
  const confirmed = window.confirm(
      `Möchtest du die Übung "${title}" wirklich löschen?`
  )

  if (!confirmed) {
    return
  }

  try {
    await deleteExercise(id)
    await loadExercises()
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Löschen der Übung'
  }
}

onMounted(loadExercises)
</script>

<template>
  <section>
    <!-- Kopfbereich -->
    <div class="page-header">
      <div>
        <h2>Übungen</h2>

        <p class="subtitle">
          Alle Übungen deiner F2-Trainingsdatenbank
        </p>
      </div>

      <RouterLink
          to="/exercises/new"
          class="primary-button"
      >
        + Neue Übung
      </RouterLink>
    </div>

    <!-- Suche / Filter -->
    <div class="filter-card">
      <div class="search-field">
        <span class="search-icon">🔎</span>

        <input
            v-model="search"
            type="text"
            placeholder="Übung suchen..."
            @keyup.enter="loadExercises"
        />
      </div>

      <input
          v-model="tag"
          class="tag-field"
          type="text"
          placeholder="Tag filtern..."
          @keyup.enter="loadExercises"
      />

      <select
          v-model="category"
          class="category-field"
          @change="loadExercises"
      >
        <option value="">
          Alle Kategorien
        </option>

        <option
            v-for="item in categories"
            :key="item.value"
            :value="item.value"
        >
          {{ item.label }}
        </option>
      </select>

      <button
          class="filter-button"
          :disabled="loading"
          @click="loadExercises"
      >
        {{ loading ? 'Laden...' : 'Suchen' }}
      </button>
    </div>

    <!-- Fehler -->
    <p
        v-if="error"
        class="error"
    >
      {{ error }}
    </p>

    <!-- Ergebnisanzahl -->
    <div
        v-if="!loading"
        class="result-info"
    >
      {{ exercises.length }}
      {{ exercises.length === 1 ? 'Übung' : 'Übungen' }}
    </div>

    <!-- Keine Übungen -->
    <div
        v-if="!loading && exercises.length === 0"
        class="empty-state"
    >
      <div class="empty-icon">
        ⚽
      </div>

      <h3>
        Keine Übungen gefunden
      </h3>

      <p>
        Passe deine Suche an oder lege eine neue Übung an.
      </p>

      <RouterLink
          to="/exercises/new"
          class="primary-button"
      >
        + Neue Übung anlegen
      </RouterLink>
    </div>

    <!-- Übungen -->
    <div
        v-else
        class="exercise-grid"
    >
      <article
          v-for="exercise in exercises"
          :key="exercise.id"
          class="exercise-card"
      >
        <!-- Kategorie / Dauer -->
        <div class="card-top">
          <span class="category">
            {{ categoryLabel(exercise.category) }}
          </span>

          <span
              v-if="exercise.durationMinutes"
              class="duration"
          >
            ⏱ {{ exercise.durationMinutes }} min
          </span>
        </div>

        <!-- Titel -->
        <h3>
          {{ exercise.title }}
        </h3>

        <!-- Beschreibung -->
        <p
            v-if="exercise.description"
            class="description"
        >
          {{ exercise.description }}
        </p>

        <!-- Tags -->
        <div
            v-if="exercise.tags.length"
            class="tags"
        >
          <span
              v-for="exerciseTag in exercise.tags"
              :key="exerciseTag"
              class="tag"
          >
            {{ exerciseTag }}
          </span>
        </div>

        <!-- Aktionen -->
        <div class="card-actions">
          <RouterLink
              :to="`/exercises/${exercise.id}/edit`"
              class="edit-button"
          >
            Bearbeiten
          </RouterLink>

          <button
              class="delete-button"
              @click="
              removeExercise(
                exercise.id,
                exercise.title
              )
            "
          >
            Löschen
          </button>
        </div>
      </article>
    </div>
  </section>
</template>

<style scoped>
/* ========================================
   Seitenkopf
   ======================================== */

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;

  margin-bottom: 2rem;
}

.page-header h2 {
  margin: 0;

  color: #172033;

  font-size: 2rem;
  font-weight: 700;
}

.subtitle {
  margin: 0.4rem 0 0;

  color: #6b7280;

  font-size: 1rem;
}


/* ========================================
   Hauptbutton
   ======================================== */

.primary-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;

  padding: 0.75rem 1.1rem;

  border: none;
  border-radius: 8px;

  background: #2f80ed;
  color: white;

  font-weight: 600;
  text-decoration: none;

  cursor: pointer;

  transition:
      background 0.15s ease,
      transform 0.15s ease;
}

.primary-button:hover {
  background: #256dcc;

  transform: translateY(-1px);
}


/* ========================================
   Suche / Filter
   ======================================== */

.filter-card {
  display: flex;
  align-items: center;

  gap: 0.75rem;

  padding: 1rem;

  margin-bottom: 1.5rem;

  background: white;

  border: 1px solid #e5e7eb;
  border-radius: 12px;

  box-shadow:
      0 2px 8px rgba(0, 0, 0, 0.04);
}


/* Suchfeld */

.search-field {
  display: flex;
  align-items: center;

  gap: 0.6rem;

  flex: 2;
  min-width: 0;

  height: 44px;

  box-sizing: border-box;

  padding: 0 0.9rem;

  border: 1px solid #d1d5db;
  border-radius: 8px;

  background: white;
}

.search-icon {
  flex-shrink: 0;

  font-size: 1rem;

  line-height: 1;
}

.search-field input {
  width: 100%;
  min-width: 0;

  padding: 0;

  border: none;
  outline: none;

  background: transparent;

  color: #172033;

  font: inherit;
}

.search-field input::placeholder {
  color: #9ca3af;
}


/* Tag-Feld */

.tag-field {
  flex: 1;
  min-width: 0;

  height: 44px;

  box-sizing: border-box;

  padding: 0 0.9rem;

  border: 1px solid #d1d5db;
  border-radius: 8px;

  background: white;

  color: #172033;

  font: inherit;

  outline: none;
}

.tag-field::placeholder {
  color: #9ca3af;
}


/* Kategorie */

.category-field {
  flex: 1;
  min-width: 0;

  height: 44px;

  box-sizing: border-box;

  padding: 0 0.9rem;

  border: 1px solid #d1d5db;
  border-radius: 8px;

  background: white;

  color: #172033;

  font: inherit;

  outline: none;

  cursor: pointer;
}


/* Fokus */

.search-field:focus-within,
.tag-field:focus,
.category-field:focus {
  border-color: #2f80ed;

  box-shadow:
      0 0 0 3px rgba(47, 128, 237, 0.1);
}


/* Suchbutton */

.filter-button {
  flex-shrink: 0;

  height: 44px;

  padding: 0 1.2rem;

  border: none;
  border-radius: 8px;

  background: #172033;
  color: white;

  font-weight: 600;

  cursor: pointer;
}

.filter-button:hover {
  background: #263249;
}

.filter-button:disabled {
  opacity: 0.6;

  cursor: default;
}


/* ========================================
   Ergebnisanzahl
   ======================================== */

.result-info {
  margin-bottom: 1rem;

  color: #6b7280;

  font-size: 0.9rem;
  font-weight: 500;
}


/* ========================================
   Übungskarten
   ======================================== */

.exercise-grid {
  display: grid;

  grid-template-columns:
    repeat(auto-fill, minmax(300px, 1fr));

  gap: 1.25rem;
}

.exercise-card {
  display: flex;
  flex-direction: column;

  min-height: 230px;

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
  transform: translateY(-2px);

  box-shadow:
      0 8px 20px rgba(0, 0, 0, 0.08);
}


/* Kategorie / Dauer */

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;

  margin-bottom: 0.75rem;
}

.category {
  display: inline-block;

  padding: 0.3rem 0.65rem;

  border-radius: 999px;

  background: #eaf2ff;
  color: #256dcc;

  font-size: 0.8rem;
  font-weight: 600;
}

.duration {
  color: #6b7280;

  font-size: 0.85rem;
}


/* Titel */

.exercise-card h3 {
  margin: 0 0 0.6rem;

  color: #172033;

  font-size: 1.2rem;
}


/* Beschreibung */

.description {
  margin: 0;

  color: #5f6877;

  line-height: 1.5;

  display: -webkit-box;

  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;

  overflow: hidden;
}


/* ========================================
   Tags
   ======================================== */

.tags {
  display: flex;

  flex-wrap: wrap;

  gap: 0.4rem;

  margin-top: 1rem;
}

.tag {
  padding: 0.3rem 0.55rem;

  border-radius: 6px;

  background: #f0f2f5;
  color: #555e6d;

  font-size: 0.78rem;
}


/* ========================================
   Karten-Aktionen
   ======================================== */

.card-actions {
  display: flex;

  gap: 0.6rem;

  margin-top: auto;
  padding-top: 1.25rem;
}


/* Bearbeiten */

.edit-button {
  flex: 1;

  padding: 0.65rem;

  border: 1px solid #d1d5db;
  border-radius: 7px;

  background: white;
  color: #172033;

  text-align: center;
  text-decoration: none;

  font-weight: 600;
}

.edit-button:hover {
  background: #f5f7fa;
}


/* Löschen */

.delete-button {
  padding: 0.65rem 0.9rem;

  border: 1px solid #f0b4b4;
  border-radius: 7px;

  background: white;
  color: #c62828;

  font-weight: 600;

  cursor: pointer;
}

.delete-button:hover {
  background: #fff4f4;
}


/* ========================================
   Keine Ergebnisse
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
  margin: 0 0 1.5rem;

  color: #6b7280;
}


/* ========================================
   Fehler
   ======================================== */

.error {
  margin-bottom: 1rem;

  padding: 0.9rem 1rem;

  border-radius: 8px;

  background: #fff4f4;
  color: #c62828;
}


/* ========================================
   Mobile
   ======================================== */

@media (max-width: 700px) {
  .page-header {
    align-items: flex-start;

    flex-direction: column;
  }

  .filter-card {
    flex-direction: column;

    align-items: stretch;
  }

  .search-field,
  .tag-field,
  .category-field,
  .filter-button {
    width: 100%;

    flex: none;
  }

  .exercise-grid {
    grid-template-columns: 1fr;
  }
}
</style>