<template>
  <div class="home-container py-4">
    <div class="content-wrapper">
      <div class="row g-4">
        <div class="col-md-6">
          <ActivityCalendar
              :activities="activities"
              @date-selected="openActivityModal"
          />
        </div>

        <div class="col-md-6">
          <MyActivities
              :activities="activities"
              :loading="loading"
              @delete-activity="deleteActivity"
          />
        </div>
      </div>
    </div>

    <div
        class="modal fade"
        id="activityModal"
        tabindex="-1"
        ref="activityModalRef"
        data-bs-backdrop="static"
    >
      <div class="modal-dialog modal-lg modal-dialog-scrollable">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Add Activity</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="submitActivity">
              <div class="row g-3">
                <div class="col-md-12">
                  <label class="form-label">Description *</label>
                  <input
                      type="text"
                      class="form-control"
                      v-model="activityForm.description"
                      placeholder="e.g., Morning 5K Run"
                      required
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Activity Type *</label>
                  <select class="form-select" v-model="activityForm.activityType" required>
                    <option value="">Select type</option>
                    <option value="Running">Running</option>
                    <option value="Cycling">Cycling</option>
                    <option value="Swimming">Swimming</option>
                    <option value="Walking">Walking</option>
                    <option value="Gym">Gym</option>
                    <option value="Yoga">Yoga</option>
                    <option value="HIIT">HIIT</option>
                    <option value="Other">Other</option>
                  </select>
                </div>

                <div class="col-md-6">
                  <label class="form-label">Date & Time *</label>
                  <input
                      type="datetime-local"
                      class="form-control"
                      v-model="activityForm.started"
                      required
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Duration (minutes) *</label>
                  <input
                      type="number"
                      class="form-control"
                      v-model.number="activityForm.duration"
                      min="1"
                      placeholder="30"
                      required
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Calories Burned *</label>
                  <input
                      type="number"
                      class="form-control"
                      v-model.number="activityForm.calories"
                      min="0"
                      placeholder="350"
                      required
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Distance (km)</label>
                  <input
                      type="number"
                      step="0.1"
                      class="form-control"
                      v-model.number="activityForm.distanceKm"
                      min="0"
                      placeholder="5.2"
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Pace (min/km)</label>
                  <input
                      type="number"
                      step="0.01"
                      class="form-control"
                      v-model.number="activityForm.paceMinPerKm"
                      min="0"
                      placeholder="5.77"
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Elevation Gain (m)</label>
                  <input
                      type="number"
                      class="form-control"
                      v-model.number="activityForm.elevationGainM"
                      min="0"
                      placeholder="45"
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Average Heart Rate (bpm)</label>
                  <input
                      type="number"
                      class="form-control"
                      v-model.number="activityForm.averageHeartRate"
                      min="0"
                      max="250"
                      placeholder="145"
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Max Heart Rate (bpm)</label>
                  <input
                      type="number"
                      class="form-control"
                      v-model.number="activityForm.maxHeartRate"
                      min="0"
                      max="250"
                      placeholder="165"
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Perceived Effort (1-10)</label>
                  <input
                      type="number"
                      class="form-control"
                      v-model.number="activityForm.perceivedEffort"
                      min="1"
                      max="10"
                      placeholder="7"
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Weather Condition</label>
                  <select class="form-select" v-model="activityForm.weatherCondition">
                    <option value="">Select weather</option>
                    <option value="Clear">Clear</option>
                    <option value="Partly Cloudy">Partly Cloudy</option>
                    <option value="Cloudy">Cloudy</option>
                    <option value="Rainy">Rainy</option>
                    <option value="Windy">Windy</option>
                    <option value="Snowy">Snowy</option>
                  </select>
                </div>

                <div class="col-md-6">
                  <label class="form-label">Temperature (°C)</label>
                  <input
                      type="number"
                      step="0.1"
                      class="form-control"
                      v-model.number="activityForm.temperatureC"
                      placeholder="15.5"
                  />
                </div>

                <div class="col-md-12">
                  <label class="form-label">Location</label>
                  <input
                      type="text"
                      class="form-control"
                      v-model="activityForm.location"
                      placeholder="e.g., Central Park"
                  />
                </div>

                <div class="col-md-12">
                  <label class="form-label">Notes</label>
                  <textarea
                      class="form-control"
                      v-model="activityForm.notes"
                      rows="3"
                      placeholder="How did you feel? Any observations?"
                  ></textarea>
                </div>
              </div>

              <div v-if="error" class="alert alert-danger mt-3">
                {{ error }}
              </div>

              <div class="modal-footer mt-4 px-0">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                  Cancel
                </button>
                <button type="submit" class="btn btn-primary" :disabled="submitting">
                  <span v-if="submitting" class="spinner-border spinner-border-sm me-2"></span>
                  {{ submitting ? 'Saving...' : 'Save Activity' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, computed, onMounted} from 'vue'
import {makeRequest, createAuthHeaders} from '@/utils/httpUtils'
import {useAuthStore} from '@/stores/auth'
import ActivityCalendar from '@/components/ActivityCalendar.vue'
import MyActivities from '@/components/MyActivities.vue'

const authStore = useAuthStore()
const userId = computed(() => authStore.user?.id || 1)

const activities = ref([])
const loading = ref(false)
const submitting = ref(false)
const error = ref('')
const activityModalRef = ref(null)

const activityForm = ref({
  description: '',
  duration: null,
  calories: null,
  started: '',
  activityType: '',
  distanceKm: null,
  paceMinPerKm: null,
  elevationGainM: null,
  averageHeartRate: null,
  maxHeartRate: null,
  perceivedEffort: null,
  weatherCondition: '',
  temperatureC: null,
  location: '',
  notes: ''
})

function openActivityModal(date) {
  const datetime = new Date(date)
  datetime.setHours(new Date().getHours())
  datetime.setMinutes(new Date().getMinutes())

  activityForm.value.started = datetime.toISOString().slice(0, 16)
  error.value = ''

  const modalElement = activityModalRef.value
  if (modalElement) {
    const bsModal = new window.bootstrap.Modal(modalElement)
    bsModal.show()
  }
}

async function submitActivity() {
  submitting.value = true
  error.value = ''

  try {
    const payload = {
      description: activityForm.value.description,
      duration: activityForm.value.duration,
      calories: activityForm.value.calories,
      started: new Date(activityForm.value.started).toISOString(),
      activityType: activityForm.value.activityType
    }

    if (activityForm.value.distanceKm) payload.distanceKm = activityForm.value.distanceKm
    if (activityForm.value.paceMinPerKm) payload.paceMinPerKm = activityForm.value.paceMinPerKm
    if (activityForm.value.elevationGainM) payload.elevationGainM = activityForm.value.elevationGainM
    if (activityForm.value.averageHeartRate) payload.averageHeartRate = activityForm.value.averageHeartRate
    if (activityForm.value.maxHeartRate) payload.maxHeartRate = activityForm.value.maxHeartRate
    if (activityForm.value.perceivedEffort) payload.perceivedEffort = activityForm.value.perceivedEffort
    if (activityForm.value.weatherCondition) payload.weatherCondition = activityForm.value.weatherCondition
    if (activityForm.value.temperatureC !== null) payload.temperatureC = activityForm.value.temperatureC
    if (activityForm.value.location) payload.location = activityForm.value.location
    if (activityForm.value.notes) payload.notes = activityForm.value.notes

    const result = await makeRequest(
        `/users/${userId.value}/activities`,
        {
          method: 'POST',
          headers: createAuthHeaders(authStore.token.value, true),
          body: JSON.stringify(payload)
        },
        'Failed to create activity'
    )

    if (result.success) {
      await fetchActivities()
      resetForm()
      const modalElement = activityModalRef.value
      if (modalElement) {
        const bsModal = window.bootstrap.Modal.getInstance(modalElement)
        if (bsModal) {
          bsModal.hide()
        }
      }
    } else {
      error.value = result.message
    }
  } catch (err) {
    error.value = 'An unexpected error occurred'
  } finally {
    submitting.value = false
  }
}

async function fetchActivities() {
  loading.value = true

  try {
    const result = await makeRequest(
        `/users/${userId.value}/activities`,
        {
          method: 'GET',
          headers: createAuthHeaders(authStore.token.value, false)
        },
        'Failed to fetch activities'
    )

    if (result.success) {
      activities.value = result.data || []
    }
  } finally {
    loading.value = false
  }
}

async function deleteActivity(activityId) {
  if (!confirm('Are you sure you want to delete this activity?')) {
    return
  }

  const result = await makeRequest(
      `/users/${userId.value}/activities?activityId=${activityId}`,
      {
        method: 'DELETE',
        headers: createAuthHeaders(authStore.token.value, false)
      },
      'Failed to delete activity'
  )

  if (result.success) {
    await fetchActivities()
  }
}

function resetForm() {
  activityForm.value = {
    description: '',
    duration: null,
    calories: null,
    started: '',
    activityType: '',
    distanceKm: null,
    paceMinPerKm: null,
    elevationGainM: null,
    averageHeartRate: null,
    maxHeartRate: null,
    perceivedEffort: null,
    weatherCondition: '',
    temperatureC: null,
    location: '',
    notes: ''
  }
}

onMounted(() => {
  fetchActivities()
})
</script>

<style scoped>
.home-container {
  display: flex;
  justify-content: center;
  min-height: 100vh;
}

.content-wrapper {
  width: 100%;
  max-width: 1400px;
  padding: 0 20px;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 0 15px;
  }
}
</style>
