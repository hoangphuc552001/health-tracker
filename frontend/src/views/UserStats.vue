<template>
  <div class="container mt-5">
    <div class="row">
      <div class="col-md-10 mx-auto">
        <h1 class="mb-4">
          <i class="bi bi-bar-chart-line-fill me-2"></i>
          My Stats
        </h1>

        <div v-if="error" class="alert alert-danger" role="alert">
          <i class="bi bi-exclamation-triangle-fill me-2"></i>
          {{ error }}
        </div>

        <div v-else class="row g-4">
          <div class="col-md-6 col-lg-4">
            <div class="card shadow-lg">
              <div class="card-body text-center">
                <i class="bi bi-activity display-4 text-primary mb-3"></i>
                <h3 class="mb-1">{{ stats.totalActivity }}</h3>
                <p class="text-muted mb-0">Total Activities</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-4">
            <div class="card shadow-lg">
              <div class="card-body text-center">
                <i class="bi bi-signpost display-4 text-success mb-3"></i>
                <h3 class="mb-1">{{ stats.totalDistance.toFixed(2) }} km</h3>
                <p class="text-muted mb-0">Total Distance</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-4">
            <div class="card shadow-lg">
              <div class="card-body text-center">
                <i class="bi bi-clock display-4 text-warning mb-3"></i>
                <h3 class="mb-1">{{ formatDuration(stats.totalDuration) }}</h3>
                <p class="text-muted mb-0">Total Duration</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-4">
            <div class="card shadow-lg">
              <div class="card-body text-center">
                <i class="bi bi-speedometer2 display-4 text-danger mb-3"></i>
                <h3 class="mb-1">{{ stats.avgPace.toFixed(2) }}</h3>
                <p class="text-muted mb-0">Avg Pace (min/km)</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-4">
            <div class="card shadow-lg">
              <div class="card-body text-center">
                <i class="bi bi-fire display-4 text-orange mb-3"></i>
                <h3 class="mb-1">{{ stats.totalCalories }}</h3>
                <p class="text-muted mb-0">Total Calories</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-4">
            <div class="card shadow-lg">
              <div class="card-body text-center">
                <i class="bi bi-heart-pulse display-4 mb-3 text-pink"></i>
                <h3 class="mb-1">{{ stats.avgHeartRate }}</h3>
                <p class="text-muted mb-0">Avg Heart Rate</p>
              </div>
            </div>
          </div>
        </div>

        <div class="row mt-5 mb-5">
          <div class="col-12">
            <div class="card shadow-lg">
              <div class="card-body">
                <div class="d-flex justify-content-between align-items-center mb-4">
                  <h5 class="mb-0">
                    <i class="bi bi-graph-up me-2"></i>
                    Activity Timeline (Last 30 Days)
                  </h5>
                </div>
                <ActivityBarChart :data="timelineData" />
              </div>
            </div>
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
import {formatDuration} from '@/utils/commonUtils.js'
import ActivityBarChart from '@/components/charts/ActivityBarChart.vue'

const authStore = useAuthStore()
const userId = computed(() => authStore.user?.value?.userId)

const error = ref(null)
const stats = ref({
  totalActivity: 0,
  totalDistance: 0,
  totalDuration: 0,
  avgPace: 0,
  totalCalories: 0,
  avgHeartRate: 0
})
const timelineData = ref([])

function getDateRange() {
  const endDate = new Date()
  const startDate = new Date()
  startDate.setDate(endDate.getDate() - 30) // Last 30 days
  
  return {
    startDate: startDate.toISOString().split('T')[0],
    endDate: endDate.toISOString().split('T')[0]
  }
}

async function fetchStats() {
  error.value = null

  try {
    const result = await activityService.getActivityStats(
        userId.value,
        authStore.token.value
    )
    if (result.success) {
      stats.value = result.data
    } else {
      error.value = result.message || 'Failed to load stats'
    }
  } catch (err) {
    error.value = 'An error occurred while fetching stats'
    console.error('Error fetching stats:', err)
  }
}

async function fetchTimeline() {
  try {
    const { startDate, endDate } = getDateRange()
    const result = await activityService.getActivityTimeline(
        userId.value,
        authStore.token.value,
        startDate,
        endDate
    )
    
    if (result.success) {
      timelineData.value = result.data || []
    }
  } catch (err) {
    console.error('Error fetching timeline:', err)
  }
}


onMounted(() => {
  fetchStats()
  fetchTimeline()
})
</script>

<style scoped>
.text-orange {
  color: #ff6b35;
}

.text-pink {
  color: #ff4081;
}

</style>
