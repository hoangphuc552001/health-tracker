<template>
  <div class="py-4">
    <div class="container">
      <div class="d-flex justify-content-between align-items-center mb-4">
        <h1>
          <i class="bi bi-calendar-check me-2"></i>
          My Plans
        </h1>
        <button class="btn btn-primary" @click="openCreatePlanModal">
          <i class="bi bi-plus-circle me-2"></i>
          Create Plan
        </button>
      </div>
      <div v-if="error" class="alert alert-danger">
        {{ error }}
      </div>
      <div class="table-responsive">
        <table class="table table-striped table-hover">
          <thead>
            <tr>
              <th>Name</th>
              <th>Description</th>
              <th>Start Date</th>
              <th>End Date</th>
              <th>Min Distance (km)</th>
              <th>Min Duration (min)</th>
              <th>Min Calories</th>
              <th>Min Activities</th>
              <th>Assign By</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="plans.length === 0">
              <td colspan="11" class="text-center text-muted">No plans found</td>
            </tr>
            <tr v-for="plan in plans" :key="plan.id">
              <td>{{ plan.name }}</td>
              <td>{{ plan.description }}</td>
              <td>{{ formatDateToLocalDateString(plan.startDate) }}</td>
              <td>{{ formatDateToLocalDateString(plan.endDate) }}</td>
              <td>{{ plan.minDistanceKm }}</td>
              <td>{{ plan.minDurationMin }}</td>
              <td>{{ plan.minCalories }}</td>
              <td>{{ plan.minActivityCount }}</td>
              <td>{{ plan.createdByEmail }}</td>
              <td>
                <span class="badge" :class="plan.status === 'ACTIVE' ? 'bg-success' : 'bg-secondary'">
                  {{ plan.status }}
                </span>
              </td>
              <td>
                <div class="d-flex gap-2">
                  <button v-if="plan.status !=='COMPLETED'" class="btn btn-sm btn-outline-primary" @click="editPlan(plan)">
                    <i class="bi bi-pencil"></i>
                  </button>
                  <button class="btn btn-sm btn-outline-danger" @click="deletePlan(plan.id)">
                    <i class="bi bi-trash"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <PlanModal
        ref="modalRef"
        v-model="form"
        :error="error"
        :is-editing="!!editingPlanId"
        :is-admin="isAdmin"
        :users="users"
        @submit="createPlan"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { planService } from '@/services/planService'
import { userService } from '@/services/userService'
import {formatDateToLocalDateString} from "@/utils/index.js"
import PlanModal from '@/components/modal/PlanModal.vue';
const authStore = useAuthStore()
const userId = computed(() => authStore.user?.value?.userId)
const isAdmin = computed(() => authStore.user?.value?.role === 'ADMIN')
const plans = ref([])
const users = ref([])
const error = ref(null)
const modalRef = ref(null)
const editingPlanId = ref(null)
const form = ref({
  name: '',
  description: '',
  startDate: '',
  endDate: '',
  minDistanceKm: null,
  minDurationMin: null,
  minCalories: null,
  minActivityCount: null,
  status: 'ACTIVE',
  assignTo: '',
})
async function openCreatePlanModal() {
  editingPlanId.value = null
  resetForm()
  error.value = null
  if (isAdmin.value) {
    await fetchUsers()
  }
  if (modalRef.value) {
    modalRef.value.show()
  }
}
async function fetchUsers() {
  try {
    const result = await userService.getAllUsers(authStore.token.value)
    if (result.success) {
      users.value = result.data || []
    }
  } catch (err) {
    console.error('Failed to fetch users', err)
  }
}
function editPlan(plan) {
  editingPlanId.value = plan.id
  form.value = {
    name: plan.name || '',
    description: plan.description || '',
    startDate: plan.startDate ? plan.startDate.split('T')[0] : '',
    endDate: plan.endDate ? plan.endDate.split('T')[0] : '',
    minDistanceKm: plan.minDistanceKm || null,
    minDurationMin: plan.minDurationMin || null,
    minCalories: plan.minCalories || null,
    minActivityCount: plan.minActivityCount || null,
    status: plan.status || 'ACTIVE',
  }
  error.value = null
  if (modalRef.value) {
    modalRef.value.show()
  }
}
async function deletePlan(planId) {
  if (!confirm('Are you sure you want to delete this plan?')) {
    return
  }
  try {
    const result = await planService.deletePlan(userId.value, authStore.token.value, planId)
    if (result.success) {
      await fetchPlans()
    } else {
      error.value = result.message
    }
  } catch (err) {
    error.value = 'Failed to delete plan'
    console.error(err)
  }
}
async function fetchPlans() {
  error.value = null
  try {
    const result = await planService.getPlans(userId.value, authStore.token.value)
    if (result.success) {
      plans.value = result.data || []
    } else {
      error.value = result.message
    }
  } catch (err) {
    error.value = 'Failed to load plans'
    console.error(err)
  }
}
async function createPlan() {
  error.value = null
  try {
    const payload = {
      name: form.value.name,
      description: form.value.description,
      startDate: form.value.startDate,
      endDate: form.value.endDate,
      status: form.value.status,
      minDistanceKm: form.value.minDistanceKm,
      minDurationMin: form.value.minDurationMin,
      minCalories: form.value.minCalories,
      minActivityCount: form.value.minActivityCount,
    }
    let result
    if (editingPlanId.value) {
      result = await planService.updatePlan(userId.value, authStore.token.value, editingPlanId.value, payload)
    } else {
      payload.createdBy = userId.value
      payload.assignTo = form.value.assignTo || ''
      const targetUserId = isAdmin.value && form.value.assignTo ? form.value.assignTo : userId.value
      result = await planService.createPlan(targetUserId, authStore.token.value, payload)
    }
    if (result.success) {
      await fetchPlans()
      editingPlanId.value = null
      if (modalRef.value) {
        modalRef.value.hide()
      }
    } else {
      error.value = result.message
    }
  } catch (err) {
    error.value = editingPlanId.value ? 'Failed to update plan' : 'Failed to create plan'
    console.error(err)
  }
}
function resetForm() {
  form.value = {
    name: '',
    description: '',
    startDate: '',
    endDate: '',
    minDistanceKm: null,
    minDurationMin: null,
    minCalories: null,
    minActivityCount: null,
    status: 'ACTIVE',
    assignTo: '',
  }
}
onMounted(() => {
  fetchPlans()
})
</script>
