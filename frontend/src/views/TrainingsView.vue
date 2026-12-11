<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { getTrainings } from '../api/trainingApi'
import type { Training } from '../types/training'

const trainings = ref<Training[]>([])
const loading = ref(false)
const error = ref<string | null>(null)

async function loadTrainings() {
  loading.value = true
  error.value = null

  try {
    trainings.value = await getTrainings()
  } catch (e) {
    error.value =
        e instanceof Error
            ? e.message
            : 'Fehler beim Laden der Trainings'
  } finally {
    loading.value = false
  }
}

onMounted(loadTrainings)
</script>

<template>
  <section>
    <!-- Kopfbereich -->
    <div class="page-header">
      <div>
        <h2>Trainings</h2>

        <p class="subtitle">
          Deine geplanten und vergangenen F2-Trainingseinheiten
        </p>
      </div>

      <RouterLink
          to="/trainings/new"
          class="primary-button"
      >
        + Neues Training
      </RouterLink>
    </div>

    <!-- Fehler -->
    <p
        v-if="error"
        class="error"
    >
      {{ error }}
    </p>

    <!-- Laden -->
    <div
        v-if="loading"
        class="loading-state"
    >
      <div class="loading-icon">⚽</div>
      <p>Trainings werden geladen...</p>
    </div>

    <!-- Keine Trainings -->
    <div
        v-else-if="trainings.length === 0"
        class="empty-state"
    >
      <div class="empty-icon">
        🏃
      </div>

      <h3>
        Noch keine Trainings vorhanden
      </h3>

      <p>
        Lege dein erstes F2-Training an und stelle deine Übungen zusammen.
      </p>

      <RouterLink
          to="/trainings/new"
          class="primary-button"
      >
        + Erstes Training anlegen
      </RouterLink>
    </div>

    <!-- Trainings -->
    <div
        v-else
        class="training-list"
    >
      <RouterLink
          v-for="training in trainings"
          :key="training.id"
          :to="`/trainings/${training.id}`"
          class="training-card"
      >
        <div class="date-box">
          <span class="date-day">
            {{ new Date(training.date + 'T00:00:00').getDate() }}
          </span>

          <span class="date-month">
            {{
              new Date(
                  training.date + 'T00:00:00'
              ).toLocaleDateString(
                  'de-DE',
                  { month: 'short' }
              )
            }}
          </span>
        </div>

        <div class="training-content">
          <h3>
            {{ training.title || 'Training ohne Titel' }}
          </h3>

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

          <p
              v-if="training.notes"
              class="training-notes"
          >
            {{ training.notes }}
          </p>
        </div>

        <div class="card-arrow">
          →
        </div>
      </RouterLink>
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
   Trainingsliste
   ======================================== */

.training-list {
  display: grid;

  gap: 1rem;
}


/* ========================================
   Training Card
   ======================================== */

.training-card {
  display: flex;
  align-items: center;

  gap: 1.25rem;

  padding: 1.25rem;

  background: white;

  border: 1px solid #e5e7eb;
  border-radius: 12px;

  color: inherit;
  text-decoration: none;

  box-shadow:
      0 2px 8px rgba(0, 0, 0, 0.04);

  transition:
      transform 0.15s ease,
      box-shadow 0.15s ease,
      border-color 0.15s ease;
}

.training-card:hover {
  transform: translateY(-2px);

  border-color: #cbd5e1;

  box-shadow:
      0 8px 20px rgba(0, 0, 0, 0.08);
}


/* ========================================
   Datum
   ======================================== */

.date-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

  flex-shrink: 0;

  width: 72px;
  height: 72px;

  border-radius: 12px;

  background: #eaf2ff;
  color: #256dcc;
}

.date-day {
  font-size: 1.8rem;
  font-weight: 700;
  line-height: 1;
}

.date-month {
  margin-top: 0.3rem;

  font-size: 0.75rem;
  font-weight: 700;

  text-transform: uppercase;
}


/* ========================================
   Training Inhalt
   ======================================== */

.training-content {
  flex: 1;

  min-width: 0;
}

.training-content h3 {
  margin: 0;

  color: #172033;

  font-size: 1.2rem;
}

.training-date {
  margin: 0.35rem 0 0;

  color: #6b7280;

  font-size: 0.9rem;

  text-transform: capitalize;
}

.training-notes {
  margin: 0.6rem 0 0;

  color: #5f6877;

  line-height: 1.4;

  display: -webkit-box;

  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;

  overflow: hidden;
}


/* ========================================
   Pfeil
   ======================================== */

.card-arrow {
  flex-shrink: 0;

  color: #9ca3af;

  font-size: 1.5rem;

  transition:
      color 0.15s ease,
      transform 0.15s ease;
}

.training-card:hover .card-arrow {
  color: #2f80ed;

  transform: translateX(3px);
}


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
   Keine Trainings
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
  max-width: 500px;

  margin: 0 auto 1.5rem;

  color: #6b7280;

  line-height: 1.5;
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

  .training-card {
    gap: 1rem;

    padding: 1rem;
  }

  .date-box {
    width: 60px;
    height: 60px;
  }

  .date-day {
    font-size: 1.5rem;
  }

  .training-content h3 {
    font-size: 1.05rem;
  }

  .card-arrow {
    font-size: 1.25rem;
  }
}
</style>