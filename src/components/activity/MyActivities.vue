<template>
  <div class="card shadow-sm">
    <div class="card-body p-3">
      <div class="d-flex mb-3">
        <h5 class="mb-1">
          <i class="bi bi-activity me-2"></i>
          My Activities</h5>
      </div>
      <div v-if="activities.length === 0" class="text-center py-5 text-muted">
        <i class="bi bi-activity fs-1 d-block mb-3"></i>
        <p>No activities found.</p>
      </div>
      <div v-else class="activities-list">
        <div v-for="activity in activities" :key="activity.id" class="card shadow-sm p-2 mb-2">
          <div class="d-flex">
            <div class="flex-grow-1">
              <h5 class="mb-1">{{ activity.description }}</h5>
              <small class="text-muted">
                <i class="bi bi-calendar3"></i>
                {{ formatDate(activity.started) }}
              </small>
            </div>
            <div class="d-flex gap-2">
              <button class="btn btn-sm btn-outline-primary" @click="handleEdit(activity)">
                <i class="bi bi-pencil"></i>
              </button>
              <button class="btn btn-sm btn-outline-danger" @click="handleDelete(activity.id)">
                <i class="bi bi-trash"></i>
              </button>
            </div>
          </div>

          <div class="activity-stats mt-3">
            <span class="badge rounded-pill bg-primary">
              <i class="bi bi-clock me-1"></i>
              {{ activity.duration }} minutes
            </span>
            <span class="badge rounded-pill bg-warning text-dark">
              <i class="bi bi-fire me-1"></i>
              {{ activity.calories }} calories
            </span>
            <span v-if="activity.distanceKm" class="badge rounded-pill bg-success">
              <i class="bi bi-signpost me-1"></i>
              {{ activity.distanceKm }} km
            </span>
            <span v-if="activity.activityType" class="badge rounded-pill bg-info text-dark " >
              <i class="bi bi-tag me-1"></i>
              {{ activity.activityType }}
            </span>
          </div>

          <div v-if="activity.notes" class="activity-notes mt-2">
            <small class="text-muted">{{ activity.notes }}</small>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {computed} from 'vue'

const props = defineProps({
  activities: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['delete-activity', 'edit-activity'])

const activities = computed(() => {
  return props.activities.sort((a, b) => new Date(b.started) - new Date(a.started))
})

function formatDate(dateString) {
  const date = new Date(dateString)
  return date.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function handleEdit(activity) {
  emit('edit-activity', activity)
}

function handleDelete(activityId) {
  emit('delete-activity', activityId)
}
</script>

<style scoped>
.card-body {
  height: 600px;
  display: flex;
  flex-direction: column;
}

.activities-list {
  overflow-y: auto;
  flex: 1;
  min-height: 0;
}

.activity-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.activity-notes {
  padding: 0.5rem;
  background: #f8f9fa;
  border-radius: 4px;
  font-style: italic;
}

.activity-notes small {
  font-size: 0.75rem;
}


@media (max-width: 768px) {
  .activity-stats {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
