<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { createTraining } from '../api/trainingApi'

const router = useRouter()

const date = ref('')
const title = ref('')
const notes = ref('')

const saving = ref(false)
const error = ref<string | null>(null)

async function saveTraining() {
  saving.value = true
  error.value = null

  try {
    const training = await createTraining({
      date: date.value,
      title: title.value || null,
      notes: notes.value || null,
    })

    router.push(`/trainings/${training.id}`)
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Unbekannter Fehler beim Speichern'
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <section>
    <div class="page-header">
      <div>
        <h2>Neues Training</h2>
        <p class="subtitle">
          Ein neues F2-Training planen
        </p>
      </div>
    </div>

    <p v-if="error" class="error">
      {{ error }}
    </p>

    <form
        class="training-form"
        @submit.prevent="saveTraining"
    >
      <!-- Grunddaten -->
      <div class="form-card">
        <div class="card-header">
          <div class="card-icon">📅</div>

          <div>
            <h3>Training</h3>
            <p>Datum und grundlegende Informationen</p>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label for="date">Datum</label>

            <input
                id="date"
                v-model="date"
                type="date"
                required
            />
          </div>

          <div class="form-group">
            <label for="title">Titel</label>

            <input
                id="title"
                v-model="title"
                type="text"
                placeholder="z. B. Dribbling und Torschuss"
            />
          </div>
        </div>
      </div>

      <!-- Notizen -->
      <div class="form-card">
        <div class="card-header">
          <div class="card-icon">📝</div>

          <div>
            <h3>Notizen</h3>
            <p>Zusätzliche Informationen zum Training</p>
          </div>
        </div>

        <div class="form-group">
          <label for="notes">Notizen</label>

          <textarea
              id="notes"
              v-model="notes"
              rows="6"
              placeholder="z. B. Schwerpunkte, Hinweise oder Besonderheiten..."
          />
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
          {{ saving ? 'Speichere...' : 'Training erstellen' }}
        </button>
      </div>
    </form>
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

.training-form {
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

.form-row {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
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
  min-height: 130px;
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

@media (max-width: 700px) {
  .page-header h2 {
    font-size: 1.5rem;
  }

  .form-card {
    padding: 1.25rem;
  }

  .form-row {
    grid-template-columns: 1fr;
    gap: 1.25rem;
  }

  .form-actions {
    flex-direction: column-reverse;
  }

  .form-actions button {
    width: 100%;
  }
}
</style>