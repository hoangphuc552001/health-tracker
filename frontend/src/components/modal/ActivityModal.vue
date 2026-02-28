<template>
  <div
      class="modal fade"
      id="activityModal"
      tabindex="-1"
      ref="modalRef"
      data-bs-backdrop="static"
  >
    <div class="modal-dialog modal-lg modal-dialog-scrollable">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">Add Activity</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handleSubmit">
            <div class="row g-3">
              <div class="col-md-12">
                <label class="form-label">Description *</label>
                <input
                    type="text"
                    class="form-control"
                    v-model="form.description"
                    required
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Activity Type *</label>
                <select class="form-select" v-model="form.activityType" required>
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
                    v-model="form.started"
                    required
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Duration (minutes) *</label>
                <input
                    type="number"
                    class="form-control"
                    v-model.number="form.duration"
                    min="1"
                    required
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Calories Burned *</label>
                <input
                    type="number"
                    class="form-control"
                    v-model.number="form.calories"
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
                    v-model.number="form.distanceKm"
                    min="0"
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Pace (min/km)</label>
                <input
                    type="number"
                    step="0.01"
                    class="form-control"
                    v-model.number="form.paceMinPerKm"
                    min="0"
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Elevation Gain (m)</label>
                <input
                    type="number"
                    class="form-control"
                    v-model.number="form.elevationGainM"
                    min="0"
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Average Heart Rate (bpm)</label>
                <input
                    type="number"
                    class="form-control"
                    v-model.number="form.averageHeartRate"
                    min="0"
                    max="250"
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Max Heart Rate (bpm)</label>
                <input
                    type="number"
                    class="form-control"
                    v-model.number="form.maxHeartRate"
                    min="0"
                    max="250"
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Perceived Effort (1-10)</label>
                <input
                    type="number"
                    class="form-control"
                    v-model.number="form.perceivedEffort"
                    min="1"
                    max="10"
                />
              </div>

              <div class="col-md-6">
                <label class="form-label">Weather Condition</label>
                <select class="form-select" v-model="form.weatherCondition">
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
                    v-model.number="form.temperatureC"
                />
              </div>

              <div class="col-md-12">
                <label class="form-label">Location</label>
                <input
                    type="text"
                    class="form-control"
                    v-model="form.location"
                />
              </div>

              <div class="col-md-12">
                <label class="form-label">Notes</label>
                <textarea
                    class="form-control"
                    v-model="form.notes"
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
              <button type="submit" class="btn btn-primary">
                <span class="me-2"></span>
                {{ 'Save' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: Object,
    required: true
  },
  error: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'submit'])

const modalRef = ref(null)
const form = ref({ ...props.modelValue })

watch(() => props.modelValue, (newValue) => {
  form.value = { ...newValue }
}, { deep: true })

watch(form, (newValue) => {
  emit('update:modelValue', newValue)
}, { deep: true })

function handleSubmit() {
  emit('submit', form.value)
}

function show() {
  const modalElement = modalRef.value
  if (modalElement) {
    const bsModal = new window.bootstrap.Modal(modalElement)
    bsModal.show()
  }
}

function hide() {
  const modalElement = modalRef.value
  if (modalElement) {
    const bsModal = window.bootstrap.Modal.getInstance(modalElement)
    if (bsModal) {
      bsModal.hide()
    }
  }
}

defineExpose({
  show,
  hide
})
</script>

