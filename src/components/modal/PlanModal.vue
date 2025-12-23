<template>
  <div class="modal fade" id="createPlanModal" tabindex="-1" ref="modalRef" data-bs-backdrop="static">
    <div class="modal-dialog modal-lg">
      <div class="modal-content">
        <div class="modal-header">
          <h5 class="modal-title">{{ props.isEditing ? 'Edit Plan' : 'Create New Plan' }}</h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handleSubmit">
            <div class="row g-3">
              <div class="col-md-12">
                <label class="form-label">Name *</label>
                <input type="text" class="form-control" v-model="form.name" required />
              </div>

              <div class="col-md-12">
                <label class="form-label">Description</label>
                <textarea class="form-control" v-model="form.description" rows="3"></textarea>
              </div>

              <div class="col-md-6">
                <label class="form-label">Start Date *</label>
                <input type="date" class="form-control" v-model="form.startDate" required />
              </div>

              <div class="col-md-6">
                <label class="form-label">End Date *</label>
                <input type="date" class="form-control" v-model="form.endDate" required />
              </div>

              <div class="col-md-6">
                <label class="form-label">Min Distance (km)</label>
                <input type="number" step="0.01" class="form-control" v-model.number="form.minDistanceKm" />
              </div>

              <div class="col-md-6">
                <label class="form-label">Min Duration (min)</label>
                <input type="number" class="form-control" v-model.number="form.minDurationMin" />
              </div>

              <div class="col-md-6">
                <label class="form-label">Min Calories</label>
                <input type="number" class="form-control" v-model.number="form.minCalories" />
              </div>

              <div class="col-md-6">
                <label class="form-label">Min Activity Count</label>
                <input type="number" class="form-control" v-model.number="form.minActivityCount" />
              </div>

              <div class="col-md-12" v-if="isAdmin && !isEditing">
                <label class="form-label">Assign To User</label>
                <select class="form-select" v-model="form.assignTo">
                  <option value="">Select User</option>
                  <option v-for="user in users" :key="user.id" :value="user.id">
                    {{ user.name }} ({{ user.email }})
                  </option>
                </select>
              </div>
            </div>

            <div v-if="error" class="alert alert-danger mt-3">
              {{ error }}
            </div>

            <div class="modal-footer mt-4 px-0">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
              <button type="submit" class="btn btn-primary">
                {{ props.isEditing ? 'Update Plan' : 'Create Plan' }}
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
import { Modal } from 'bootstrap'
  const props = defineProps({
    modelValue: {
      type: Object,
      required: true
    },
    error: {
      type: String,
      default: ''
    },
    isEditing: {
      type: Boolean,
      default: false
    },
    isAdmin: {
      type: Boolean,
      default: false
    },
    users: {
      type: Array,
      default: () => []
    }
  })
const emit = defineEmits(['update:modelValue', 'submit'])
const modalRef = ref(null)
const form = ref({ ...props.modelValue })
let isUpdateFromProps = false
watch(() => props.modelValue, (newValue) => {
  isUpdateFromProps = true
  form.value = { ...newValue }
  isUpdateFromProps = false
}, { deep: true })
watch(form, (newValue) => {
  if (!isUpdateFromProps) {
    emit('update:modelValue', { ...newValue })
  }
}, { deep: true })
function handleSubmit() {
  emit('submit', form.value)
}
function show() {
  const modalElement = modalRef.value
  if (modalElement) {
    const bsModal = new Modal(modalElement)
    bsModal.show()
  }
}
function hide() {
  const modalElement = modalRef.value
  if (modalElement) {
    const bsModal = Modal.getInstance(modalElement)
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