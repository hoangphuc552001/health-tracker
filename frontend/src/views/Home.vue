<template>
  <div class="home-container py-4">
    <div class="content-wrapper">
      <h1 class="mb-4">
        <i class="bi bi-activity me-2"></i>
        My Activity
      </h1>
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
              @edit-activity="editActivity"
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
            <h5 class="modal-title">{{ editingActivityId ? 'Edit Activity' : 'Add Activity' }}</h5>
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
                  />
                </div>

                <div class="col-md-6">
                  <label class="form-label">Elevation Gain (m)</label>
                  <input
                      type="number"
                      class="form-control"
                      v-model.number="activityForm.elevationGainM"
                      min="0"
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
                  />
                </div>

                <div class="col-md-12">
                  <label class="form-label">Location</label>
                  <input
                      type="text"
                      class="form-control"
                      v-model="activityForm.location"
                  />
                </div>

                <div class="col-md-12">
                  <label class="form-label">Notes</label>
                  <textarea
                      class="form-control"
                      v-model="activityForm.notes"
                      rows="3"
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
                  {{ submitting ? 'Saving...' : (editingActivityId ? 'Update Activity' : 'Save Activity') }}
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
import {useAuthStore} from '@/stores/auth'
import {activityService} from '@/services/activityService'
import {Modal} from 'bootstrap'
import ActivityCalendar from "@/components/activity/ActivityCalendar.vue";
import MyActivities from "@/components/activity/MyActivities.vue";
const authStore = useAuthStore()
const userId = computed(() => authStore.user?.value?.userId)

const activities = ref([])
const submitting = ref(false)
const error = ref('')
const activityModalRef = ref(null)
const editingActivityId = ref(null)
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
  editingActivityId.value = null
  resetForm()
  const datetime = new Date(date)
  datetime.setHours(new Date().getHours())
  datetime.setMinutes(new Date().getMinutes())
  activityForm.value.started = datetime.toISOString().slice(0, 16)
  error.value = ''
  const modalElement = activityModalRef.value
  if (modalElement) {
    const bsModal = new Modal(modalElement)
    bsModal.show()
  }
}

function editActivity(activity) {
  editingActivityId.value = activity.id
  activityForm.value = {
    description: activity.description || '',
    duration: activity.duration || null,
    calories: activity.calories || null,
    started: activity.started ? new Date(activity.started).toISOString().slice(0, 16) : '',
    activityType: activity.activityType || '',
    distanceKm: activity.distanceKm || null,
    paceMinPerKm: activity.paceMinPerKm || null,
    elevationGainM: activity.elevationGainM || null,
    averageHeartRate: activity.averageHeartRate || null,
    maxHeartRate: activity.maxHeartRate || null,
    perceivedEffort: activity.perceivedEffort || null,
    weatherCondition: activity.weatherCondition || '',
    temperatureC: activity.temperatureC || null,
    location: activity.location || '',
    notes: activity.notes || ''
  }
  
  error.value = ''
  const modalElement = activityModalRef.value
  if (modalElement) {
    const bsModal = new Modal(modalElement)
    bsModal.show()
  }
}

async function submitActivity() {
  submitting.value = true
  error.value = ''

  try {
    let result
    if (editingActivityId.value) {
      result = await activityService.updateActivity(
        userId.value,
        authStore.token.value,
        editingActivityId.value,
        activityForm.value
      )
    } else {
      result = await activityService.createActivity(
        userId.value,
        authStore.token.value,
        activityForm.value
      )
    }
    if (result.success) {
      await fetchActivities()
      resetForm()
      editingActivityId.value = null
      const modalElement = activityModalRef.value
      if (modalElement) {
        const bsModal = Modal.getInstance(modalElement)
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
  try {
    console.log('Fetching activities for userId:', userId.value)
    const result = await activityService.fetchActivities(
      userId.value,
      authStore.token.value
    )

    if (result.success) {
      activities.value = result.data || []
    }
  } catch (err) {
    console.error('Error fetching activities:', err)
  }
}

async function deleteActivity(activityId) {
  if (!confirm('Are you sure you want to delete this activity?')) {
    return
  }

  const result = await activityService.deleteActivity(
    userId.value,
    authStore.token.value,
    activityId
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
