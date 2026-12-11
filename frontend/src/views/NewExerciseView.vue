<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { createExercise, saveExerciseDrawing } from '../api/exerciseApi'
import ExerciseDrawingEditor from '../components/ExerciseDrawingEditor.vue'

const title = ref('')
const description = ref('')
const setup = ref('')
const coaching = ref('')
const durationMinutes = ref<number | null>(null)
const category = ref('')
const tags = ref('')

const router = useRouter()

const loading = ref(false)
const error = ref<string | null>(null)
const drawingEditor = ref<InstanceType<typeof ExerciseDrawingEditor> | null>(null)

async function saveExercise() {
  loading.value = true
  error.value = null

  try {
    const tagList = tags.value
        .split(',')
        .map(tag => tag.trim())
        .filter(tag => tag.length > 0)

    const exercise = await createExercise({
      title: title.value,
      description: description.value || null,
      setup: setup.value || null,
      coaching: coaching.value || null,
      durationMinutes: durationMinutes.value,
      category: category.value,
      tags: tagList,
    })

    if (drawingEditor.value) {
      const drawingJson =
          drawingEditor.value.serializeDrawing()

      await saveExerciseDrawing(
          exercise.id,
          drawingJson
      )
    }

    router.push(`/exercises/${exercise.id}`)
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Unbekannter Fehler beim Speichern'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section>
    <!-- Kopfbereich -->
    <div class="page-header">
      <div>
        <h2>Neue Übung</h2>

        <p class="subtitle">
          Neue Übung für die F2-Trainingsdatenbank anlegen
        </p>
      </div>
    </div>

    <!-- Formular -->
    <form
        class="exercise-form"
        @submit.prevent="saveExercise"
    >
      <!-- Grunddaten -->
      <div class="form-card">
        <div class="section-title">
          <div class="section-icon">
            ⚽
          </div>

          <div>
            <h3>Grunddaten</h3>
            <p>
              Name und Einordnung der Übung
            </p>
          </div>
        </div>

        <div class="form-group">
          <label for="title">
            Titel
            <span class="required">*</span>
          </label>

          <input
              id="title"
              v-model="title"
              type="text"
              placeholder="z. B. Torschuss nach Dribbling"
          />
        </div>

        <div class="form-row">
          <div class="form-group">
            <label for="duration">
              Dauer
            </label>

            <div class="input-with-unit">
              <input
                  id="duration"
                  v-model.number="durationMinutes"
                  type="number"
                  min="1"
                  placeholder="10"
              />

              <span>Minuten</span>
            </div>
          </div>

          <div class="form-group">
            <label for="category">Kategorie</label>

            <select
                id="category"
                v-model="category"
                required
            >
              <option value="" disabled>
                Kategorie auswählen
              </option>

              <option value="AUFWÄRMEN">
                Aufwärmen
              </option>

              <option value="TECHNIK">
                Technik
              </option>

              <option value="TORSCHUSS">
                Torschuss
              </option>

              <option value="ZWEIKAMPF">
                Zweikampf
              </option>

              <option value="PASSEN">
                Passen
              </option>

              <option value="KOORDINATION">
                Koordination
              </option>

              <option value="SPIELFORM">
                Spielform
              </option>

              <option value="SONSTIGE">
                Sonstige
              </option>
            </select>
          </div>
        </div>
      </div>

      <!-- Beschreibung -->
      <div class="form-card">
        <div class="section-title">
          <div class="section-icon">
            📝
          </div>

          <div>
            <h3>Übung beschreiben</h3>
            <p>
              Ablauf und Organisation der Übung
            </p>
          </div>
        </div>

        <div class="form-group">
          <label for="description">
            Beschreibung
          </label>

          <textarea
              id="description"
              v-model="description"
              rows="5"
              placeholder="Was wird bei der Übung gemacht?"
          />
        </div>

        <div class="form-group">
          <label for="setup">
            Aufbau
          </label>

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
        <div class="section-title">
          <div class="section-icon">
            🎯
          </div>

          <div>
            <h3>Coaching</h3>
            <p>
              Wichtige Punkte für den Trainer
            </p>
          </div>
        </div>

        <div class="form-group">
          <label for="coaching">
            Coaching
          </label>

          <textarea
              id="coaching"
              v-model="coaching"
              rows="5"
              placeholder="Worauf sollen die Kinder achten?"
          />
        </div>
      </div>

      <!-- Tags -->
      <div class="form-card">
        <div class="section-title">
          <div class="section-icon">
            🏷️
          </div>

          <div>
            <h3>Tags</h3>
            <p>
              Übung später leichter wiederfinden
            </p>
          </div>
        </div>

        <div class="form-group">
          <label for="tags">
            Tags
          </label>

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

      <!-- Fehler -->
      <p
          v-if="error"
          class="error"
      >
        {{ error }}
      </p>

      <div class="form-card">
        <div class="card-header">
          <div class="card-icon">🖊️</div>

          <div>
            <h3>Zeichnung</h3>
            <p>Aufbau und Ablauf der Übung darstellen</p>
          </div>
        </div>

        <ExerciseDrawingEditor ref="drawingEditor" />
      </div>

      <!-- Aktionen -->
      <div class="form-actions">
        <button
            type="button"
            class="cancel-button"
            @click="router.back()"
        >
          Abbrechen
        </button>

        <button
            type="submit"
            class="primary-button"
            :disabled="loading"
        >
          {{ loading ? 'Speichere...' : 'Übung speichern' }}
        </button>
      </div>
    </form>
  </section>
</template>

<style scoped>
/* ========================================
   Seitenkopf
   ======================================== */

.page-header {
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
   Formular
   ======================================== */

.exercise-form {
  max-width: 900px;
}


/* ========================================
   Formular-Karte
   ======================================== */

.form-card {
  padding: 1.5rem;

  margin-bottom: 1.25rem;

  background: white;

  border: 1px solid #e5e7eb;
  border-radius: 12px;

  box-shadow:
      0 2px 8px rgba(0, 0, 0, 0.04);
}


/* ========================================
   Abschnittsüberschrift
   ======================================== */

.section-title {
  display: flex;
  align-items: center;

  gap: 0.75rem;

  margin-bottom: 1.5rem;

  padding-bottom: 1rem;

  border-bottom: 1px solid #eef0f3;
}

.section-icon {
  display: flex;
  align-items: center;
  justify-content: center;

  width: 40px;
  height: 40px;

  flex-shrink: 0;

  border-radius: 9px;

  background: #eaf2ff;

  font-size: 1.15rem;
}

.section-title h3 {
  margin: 0;

  color: #172033;

  font-size: 1.1rem;
}

.section-title p {
  margin: 0.2rem 0 0;

  color: #6b7280;

  font-size: 0.85rem;
}


/* ========================================
   Form Groups
   ======================================== */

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

.required {
  color: #c62828;
}


/* ========================================
   Eingabefelder
   ======================================== */

.form-group input,
.form-group textarea {
  box-sizing: border-box;

  width: 100%;

  padding: 0.8rem 0.9rem;

  border: 1px solid #d1d5db;
  border-radius: 8px;

  background: white;

  color: #172033;

  font: inherit;

  outline: none;

  transition:
      border-color 0.15s ease,
      box-shadow 0.15s ease;
}

.form-group input {
  height: 44px;
}

.form-group textarea {
  line-height: 1.5;

  resize: vertical;
}

.form-group input::placeholder,
.form-group textarea::placeholder {
  color: #9ca3af;
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: #2f80ed;

  box-shadow:
      0 0 0 3px rgba(47, 128, 237, 0.1);
}


/* ========================================
   Zwei Spalten
   ======================================== */

.form-row {
  display: grid;

  grid-template-columns: 1fr 1fr;

  gap: 1rem;
}


/* ========================================
   Dauer + Einheit
   ======================================== */

.input-with-unit {
  display: flex;
  align-items: center;

  gap: 0.75rem;
}

.input-with-unit input {
  width: 130px;
}

.input-with-unit span {
  color: #6b7280;

  font-size: 0.9rem;
}


/* ========================================
   Hilfe
   ======================================== */

.form-group small {
  margin-top: 0.45rem;

  color: #6b7280;

  font-size: 0.8rem;
}


/* ========================================
   Fehler
   ======================================== */

.error {
  margin: 0 0 1rem;

  padding: 0.9rem 1rem;

  border: 1px solid #f0b4b4;
  border-radius: 8px;

  background: #fff4f4;
  color: #c62828;
}


/* ========================================
   Aktionen
   ======================================== */

.form-actions {
  display: flex;
  justify-content: flex-end;

  gap: 0.75rem;

  margin-top: 1.5rem;
}

.cancel-button,
.primary-button {
  min-height: 44px;

  padding: 0 1.2rem;

  border-radius: 8px;

  font: inherit;
  font-weight: 600;

  cursor: pointer;
}

.cancel-button {
  border: 1px solid #d1d5db;

  background: white;
  color: #172033;
}

.cancel-button:hover {
  background: #f5f7fa;
}

.primary-button {
  border: 1px solid #2f80ed;

  background: #2f80ed;
  color: white;
}

.primary-button:hover {
  background: #256dcc;
}

.primary-button:disabled {
  opacity: 0.6;

  cursor: default;
}


/* ========================================
   Mobile
   ======================================== */

@media (max-width: 700px) {
  .page-header h2 {
    font-size: 1.6rem;
  }

  .form-card {
    padding: 1.1rem;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .input-with-unit input {
    width: 100%;
  }

  .form-actions {
    flex-direction: column-reverse;
  }

  .cancel-button,
  .primary-button {
    width: 100%;
  }
}
</style>