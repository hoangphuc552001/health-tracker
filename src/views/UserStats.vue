<template>
  <div class="container mt-5">
    <div class="row">
      <div class="col-md-10 mx-auto">
        <h1 class="mb-4">My Stats</h1>
        
        <div class="row g-4">
          <div class="col-md-6 col-lg-3">
            <div class="card stats-card">
              <div class="card-body text-center">
                <i class="fa-solid fa-person-running fa-3x text-primary mb-3"></i>
                <h3 class="mb-1">{{ totalRuns }}</h3>
                <p class="text-muted mb-0">Total Runs</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-3">
            <div class="card stats-card">
              <div class="card-body text-center">
                <i class="fa-solid fa-road fa-3x text-success mb-3"></i>
                <h3 class="mb-1">{{ totalDistance }} km</h3>
                <p class="text-muted mb-0">Total Distance</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-3">
            <div class="card stats-card">
              <div class="card-body text-center">
                <i class="fa-solid fa-clock fa-3x text-warning mb-3"></i>
                <h3 class="mb-1">{{ totalTime }}</h3>
                <p class="text-muted mb-0">Total Time</p>
              </div>
            </div>
          </div>

          <div class="col-md-6 col-lg-3">
            <div class="card stats-card">
              <div class="card-body text-center">
                <i class="fa-solid fa-gauge-high fa-3x text-danger mb-3"></i>
                <h3 class="mb-1">{{ avgPace }}</h3>
                <p class="text-muted mb-0">Avg Pace (min/km)</p>
              </div>
            </div>
          </div>
        </div>

        <div class="row mt-4">
          <div class="col-12">
            <div class="card">
              <div class="card-header">
                <h5 class="mb-0">Recent Activities</h5>
              </div>
              <div class="card-body">
                <div class="table-responsive">
                  <table class="table table-hover">
                    <thead>
                      <tr>
                        <th>Date</th>
                        <th>Distance</th>
                        <th>Duration</th>
                        <th>Pace</th>
                        <th>Calories</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="activity in recentActivities" :key="activity.id">
                        <td>{{ activity.date }}</td>
                        <td>{{ activity.distance }} km</td>
                        <td>{{ activity.duration }}</td>
                        <td>{{ activity.pace }} min/km</td>
                        <td>{{ activity.calories }} kcal</td>
                      </tr>
                      <tr v-if="recentActivities.length === 0">
                        <td colspan="5" class="text-center text-muted">No activities yet</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const totalRuns = ref(0)
const totalDistance = ref(0)
const totalTime = ref('0h 0m')
const avgPace = ref('0:00')

const recentActivities = ref([])
</script>

<style scoped>
.stats-card {
  border: none;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  transition: transform 0.2s;
}

.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.15);
}

.stats-card h3 {
  font-size: 2rem;
  font-weight: bold;
  color: #333;
}

.card-header {
  background-color: #f8f9fa;
  border-bottom: 2px solid #dee2e6;
}
</style>
