<template>
  <div class="card shadow-sm">
    <div class="card-body p-3">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h5 class="mb-0">My Activities</h5>
        <select class="form-select w-auto" v-model="filterPeriod"
            style="appearance: none;-webkit-appearance: none;-moz-appearance: none;background-image: none !important;">
          <option value="all">All Time</option>
          <option value="this-month">This Month</option>
          <option value="last-7-days">Last 7 Days</option>
          <option value="today">Today</option>
        </select>

      </div>
      <div v-if="loading" class="text-center py-5">
        <div class="spinner-border text-primary" role="status">
          <span class="visually-hidden">Loading...</span>
        </div>
      </div>
      <div v-else-if="filteredActivities.length === 0" class="text-center py-5 text-muted">
        <i class="bi bi-activity fs-1 d-block mb-3"></i>
        <p>No activities found.</p>
      </div>
      <div v-else class="activities-list">
        <div v-for="activity in filteredActivities" :key="activity.id" class="activity-card mb-2">
          <div class="activity-header d-flex justify-content-between align-items-start">
            <div class="flex-grow-1">
              <h5 class="activity-title mb-1">{{ activity.description }}</h5>
              <small class="text-muted">
                <i class="bi bi-calendar3"></i>
                {{ formatDate(activity.started) }}
              </small>
            </div>
            <button class="btn btn-sm btn-outline-danger" @click="handleDelete(activity.id)">
              <i class="bi bi-trash"></i>
            </button>
          </div>

          <div class="activity-stats mt-3">
            <span class="stat-badge duration">
              <i class="bi bi-clock"></i>
              {{ activity.duration }} minutes
            </span>
            <span class="stat-badge calories">
              <i class="bi bi-fire"></i>
              {{ activity.calories }} calories
            </span>
            <span v-if="activity.distanceKm" class="stat-badge distance">
              <i class="bi bi-signpost"></i>
              {{ activity.distanceKm }} km
            </span>
            <span v-if="activity.activityType" class="stat-badge type">
              <i class="bi bi-tag"></i>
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
import {ref, computed} from 'vue'

const props = defineProps({
  activities: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['delete-activity'])

const filterPeriod = ref('this-month')

const filteredActivities = computed(() => {
  const now = new Date()

  return props.activities.filter(activity => {
    const activityDate = new Date(activity.started)

    switch (filterPeriod.value) {
      case 'today':
        return activityDate.toDateString() === now.toDateString()
      case 'last-7-days': {
        const sevenDaysAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000)
        return activityDate >= sevenDaysAgo
      }
      case 'this-month':
        return activityDate.getMonth() === now.getMonth() &&
            activityDate.getFullYear() === now.getFullYear()
      default:
        return true
    }
  }).sort((a, b) => new Date(b.started) - new Date(a.started))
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

.activity-card {
  border: 1px solid #e9ecef;
  border-left: 3px solid #0d6efd;
  border-radius: 6px;
  padding: 0.875rem;
  background: white;
  transition: all 0.2s ease;
}

.activity-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.activity-title {
  font-size: 0.95rem;
  font-weight: 600;
  color: #212529;
}

.activity-header small {
  font-size: 0.75rem;
}

.activity-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.stat-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 16px;
  font-size: 0.75rem;
  font-weight: 500;
}

.stat-badge.duration {
  background: #e7f1ff;
  color: #0d6efd;
}

.stat-badge.calories {
  background: #fff3cd;
  color: #ff6b35;
}

.stat-badge.distance {
  background: #d1f4e0;
  color: #28a745;
}

.stat-badge.type {
  background: #f3e5f5;
  color: #9c27b0;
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

.form-select {
  font-size: 0.875rem;
  padding: 0.375rem 0.75rem;
}

@media (max-width: 768px) {
  .activity-stats {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
