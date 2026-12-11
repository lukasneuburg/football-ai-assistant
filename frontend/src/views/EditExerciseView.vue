<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import {
  getExercise,
  updateExercise,
  getExerciseDrawing,
  saveExerciseDrawing,
} from '../api/exerciseApi'
import ExerciseDrawingEditor from '../components/ExerciseDrawingEditor.vue'
import { nextTick, onMounted, ref } from 'vue'

const route = useRoute()
const router = useRouter()

const title = ref('')
const description = ref('')
const setup = ref('')
const coaching = ref('')
const durationMinutes = ref<number | null>(null)
const category = ref('')
const tags = ref('')

const loading = ref(true)
const saving = ref(false)
const error = ref<string | null>(null)
const drawingEditor = ref<InstanceType<typeof ExerciseDrawingEditor> | null>(null)

async function loadExercise() {
  loading.value = true
  error.value = null

  try {
    const exercise = await getExercise(route.params.id as string)

    title.value = exercise.title
    description.value = exercise.description ?? ''
    setup.value = exercise.setup ?? ''
    coaching.value = exercise.coaching ?? ''
    durationMinutes.value = exercise.durationMinutes
    category.value = exercise.category
    tags.value = exercise.tags.join(', ')

    const drawingJson = await getExerciseDrawing(
        route.params.id as string
    )

    if (drawingJson) {
      await nextTick()

      drawingEditor.value?.loadDrawing(drawingJson)
    }
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Unbekannter Fehler beim Laden'
  } finally {
    loading.value = false
  }
}

async function saveExercise() {
  saving.value = true
  error.value = null

  try {
    const tagList = tags.value
        .split(',')
        .map(tag => tag.trim())
        .filter(tag => tag.length > 0)

    await updateExercise(
        route.params.id as string,
        {
          title: title.value,
          description: description.value || null,
          setup: setup.value || null,
          coaching: coaching.value || null,
          durationMinutes: durationMinutes.value,
          category: category.value,
          tags: tagList,
        }
    )

    if (drawingEditor.value) {
      const drawingJson =
          drawingEditor.value.serializeDrawing()

      await saveExerciseDrawing(
          route.params.id as string,
          drawingJson
      )
    }

    router.push('/exercises')
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Unbekannter Fehler beim Speichern'
  } finally {
    saving.value = false
  }
}

onMounted(loadExercise)
</script>

<template>
  <section>
    <div v-if="loading" class="state-card">
      <div class="state-icon">⏳</div>
      <p>Übung wird geladen...</p>
    </div>

    <div v-else>
      <div class="page-header">
        <div>
          <h2>Übung bearbeiten</h2>
          <p class="subtitle">
            Übung aus der F2-Trainingsdatenbank bearbeiten
          </p>
        </div>
      </div>

      <p v-if="error" class="error">
        {{ error }}
      </p>

      <form
          class="exercise-form"
          @submit.prevent="saveExercise"
      >
        <!-- Grunddaten -->
        <div class="form-card">
          <div class="card-header">
            <div class="card-icon">⚽</div>
            <div>
              <h3>Grunddaten</h3>
              <p>Die wichtigsten Informationen zur Übung</p>
            </div>
          </div>

          <div class="form-group">
            <label for="title">Titel</label>
            <input
                id="title"
                v-model="title"
                type="text"
                placeholder="z. B. Dribbling durch Hütchentor"
                required
            />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="duration">
                Dauer (Minuten)
              </label>

              <input
                  id="duration"
                  v-model.number="durationMinutes"
                  type="number"
                  min="1"
                  placeholder="z. B. 10"
              />
            </div>

            <div class="form-group">
              <label for="category">Kategorie</label>

              <input
                  id="category"
                  v-model="category"
                  type="text"
                  placeholder="z. B. Technik"
                  required
              />
            </div>
          </div>
        </div>

        <!-- Beschreibung -->
        <div class="form-card">
          <div class="card-header">
            <div class="card-icon">📝</div>
            <div>
              <h3>Übung beschreiben</h3>
              <p>Ablauf und Organisation der Übung</p>
            </div>
          </div>

          <div class="form-group">
            <label for="description">Beschreibung</label>

            <textarea
                id="description"
                v-model="description"
                rows="5"
                placeholder="Wie läuft die Übung ab?"
            />
          </div>

          <div class="form-group">
            <label for="setup">Aufbau</label>

            <textarea
                id="setup"
                v-model="setup"
                rows="5"
                placeholder="Wie wird die Übung aufgebaut?"
            />
          </div>
        </div>

        <!-- Coaching -->
        <div class="form-card">
          <div class="card-header">
            <div class="card-icon">🎯</div>
            <div>
              <h3>Coaching</h3>
              <p>Worauf sollen die Kinder achten?</p>
            </div>
          </div>

          <div class="form-group">
            <label for="coaching">Coachingpunkte</label>

            <textarea
                id="coaching"
                v-model="coaching"
                rows="5"
                placeholder="Wichtige Coachingpunkte, Korrekturen und Hinweise..."
            />
          </div>
        </div>

        <!-- Tags -->
        <div class="form-card">
          <div class="card-header">
            <div class="card-icon">🏷️</div>
            <div>
              <h3>Tags</h3>
              <p>Übung später leichter wiederfinden</p>
            </div>
          </div>

          <div class="form-group">
            <label for="tags">Tags</label>

            <input
                id="tags"
                v-model="tags"
                type="text"
                placeholder="z. B. Torschuss, Technik, Dribbling"
            />

            <small>
              Mehrere Tags durch Komma trennen.
            </small>
          </div>
        </div>

        <!-- Aktionen -->
        <div class="form-actions">
          <button
              type="button"
              class="secondary-button"
              @click="router.back()"
          >
            Abbrechen
          </button>

          <button
              type="submit"
              class="primary-button"
              :disabled="saving"
          >
            {{ saving ? 'Speichere...' : 'Änderungen speichern' }}
          </button>
        </div>
      </form>
    </div>
  </section>
</template>

<style scoped>
.page-header {
  margin-bottom: 2rem;
}

.page-header h2 {
  margin: 0;
  color: #172033;
  font-size: 1.8rem;
}

.subtitle {
  margin: 0.35rem 0 0;
  color: #6b7280;
}

.exercise-form {
  max-width: 900px;
}

.form-card {
  margin-bottom: 1.25rem;
  padding: 1.5rem;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.9rem;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eef0f3;
}

.card-icon {
  width: 42px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #eef5ff;
  border-radius: 10px;
  font-size: 1.2rem;
  flex-shrink: 0;
}

.card-header h3 {
  margin: 0;
  color: #172033;
  font-size: 1.05rem;
}

.card-header p {
  margin: 0.2rem 0 0;
  color: #6b7280;
  font-size: 0.85rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  margin-bottom: 1.25rem;
}

.form-group:last-child {
  margin-bottom: 0;
}

.form-group label {
  margin-bottom: 0.5rem;
  color: #374151;
  font-size: 0.9rem;
  font-weight: 600;
}

.form-group input,
.form-group textarea {
  width: 100%;
  box-sizing: border-box;
  padding: 0.75rem 0.85rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  background: white;
  color: #172033;
  font: inherit;
  font-size: 0.95rem;
  transition:
      border-color 0.15s ease,
      box-shadow 0.15s ease;
}

.form-group input {
  height: 44px;
}

.form-group textarea {
  resize: vertical;
  min-height: 110px;
  line-height: 1.5;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #2f80ed;
  box-shadow: 0 0 0 3px rgba(47, 128, 237, 0.1);
}

.form-group input::placeholder,
.form-group textarea::placeholder {
  color: #9ca3af;
}

.form-group small {
  margin-top: 0.45rem;
  color: #6b7280;
  font-size: 0.8rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 1.5rem;
}

button {
  min-height: 44px;
  padding: 0.7rem 1.2rem;
  border-radius: 8px;
  font: inherit;
  font-weight: 600;
  cursor: pointer;
  transition:
      background 0.15s ease,
      border-color 0.15s ease,
      opacity 0.15s ease;
}

.secondary-button {
  border: 1px solid #d1d5db;
  background: white;
  color: #374151;
}

.secondary-button:hover {
  background: #f9fafb;
}

.primary-button {
  border: 1px solid #2f80ed;
  background: #2f80ed;
  color: white;
}

.primary-button:hover {
  background: #2474db;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.error {
  margin: 0 0 1rem;
  padding: 0.85rem 1rem;
  border: 1px solid #fecaca;
  border-radius: 8px;
  background: #fef2f2;
  color: #b91c1c;
}

.state-card {
  padding: 3rem 2rem;
  text-align: center;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
}

.state-icon {
  margin-bottom: 0.75rem;
  font-size: 1.8rem;
}

.state-card p {
  margin: 0;
  color: #6b7280;
}

@media (max-width: 700px) {
  .page-header h2 {
    font-size: 1.5rem;
  }

  .form-card {
    padding: 1.25rem;
  }

  .form-row {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .form-actions {
    flex-direction: column-reverse;
  }

  .form-actions button {
    width: 100%;
  }
}
</style>