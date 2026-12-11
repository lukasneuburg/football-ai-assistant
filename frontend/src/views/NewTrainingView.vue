<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { createTraining } from '../api/trainingApi'

const router = useRouter()

const date = ref('')
const title = ref('')
const notes = ref('')

const loading = ref(false)
const error = ref<string | null>(null)

async function saveTraining() {
  loading.value = true
  error.value = null

  try {
    await createTraining({
      date: date.value,
      title: title.value || null,
      notes: notes.value || null,
    })

    router.push('/trainings')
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
    <div class="page-header">
      <div>
        <h2>Neues Training</h2>
        <p class="subtitle">
          Neues Training für die F2 anlegen
        </p>
      </div>
    </div>

    <form
        class="training-form"
        @submit.prevent="saveTraining"
    >
      <div class="form-group">
        <label for="date">Datum</label>

        <input
            id="date"
            v-model="date"
            type="date"
        />
      </div>

      <div class="form-group">
        <label for="title">Titel</label>

        <input
            id="title"
            v-model="title"
            type="text"
            placeholder="z. B. Dribbling und 1 gegen 1"
        />
      </div>

      <div class="form-group">
        <label for="notes">Notizen</label>

        <textarea
            id="notes"
            v-model="notes"
            rows="5"
            placeholder="Notizen zum Training..."
        />
      </div>

      <p v-if="error" class="error">
        {{ error }}
      </p>

      <div class="form-actions">
        <button
            type="button"
            @click="router.back()"
        >
          Abbrechen
        </button>

        <button
            type="submit"
            class="primary"
            :disabled="loading"
        >
          {{ loading ? 'Speichere...' : 'Training speichern' }}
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
}

.subtitle {
  margin-top: 0.25rem;
  color: #666;
}

.training-form {
  max-width: 800px;
}

.form-group {
  display: flex;
  flex-direction: column;
  margin-bottom: 1.5rem;
}

.form-group label {
  font-weight: 600;
  margin-bottom: 0.5rem;
}

.form-group input,
.form-group textarea {
  padding: 0.75rem;
  font-size: 1rem;
  font-family: inherit;
  border: 1px solid #ccc;
  border-radius: 6px;
  box-sizing: border-box;
}

.form-group textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
}

button {
  padding: 0.75rem 1.25rem;
  border: 1px solid #ccc;
  border-radius: 6px;
  background: white;
  cursor: pointer;
}

button.primary {
  background: #222;
  color: white;
  border-color: #222;
}

button:hover {
  opacity: 0.85;
}

.error {
  color: #c00;
  margin-bottom: 1rem;
}
</style>