<template>
  <div class="card shadow-sm">
    <div class="card-body p-3">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <button class="btn btn-outline-primary btn-sm" @click="previousMonth">
          <i class="bi bi-chevron-left"></i>
        </button>
        <h5 class="mb-0">{{ currentMonthYear }}</h5>
        <button class="btn btn-outline-primary btn-sm" @click="nextMonth">
          <i class="bi bi-chevron-right"></i>
        </button>
      </div>
      
      <div class="calendar-grid">
        <div class="calendar-header" v-for="day in weekDays" :key="day">
          {{ day }}
        </div>
        
        <div
          v-for="(date, index) in calendarDates"
          :key="index"
          class="calendar-date"
          :class="{
            'other-month': !date.isCurrentMonth,
            'today': date.isToday,
            'has-activity': hasActivity(date.date)
          }"
          @click="handleDateClick(date.date)"
        >
          <span class="date-number">{{ date.day }}</span>
          <span v-if="hasActivity(date.date)" class="activity-indicator"></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  activities: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['date-selected'])

const currentDate = ref(new Date())
const weekDays = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']

const currentMonthYear = computed(() => {
  return currentDate.value.toLocaleDateString('en-US', {
    month: 'long',
    year: 'numeric'
  })
})

const calendarDates = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()
  
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const prevLastDay = new Date(year, month, 0)
  
  const firstDayWeek = firstDay.getDay()
  const lastDate = lastDay.getDate()
  const prevLastDate = prevLastDay.getDate()
  
  const dates = []
  
  for (let i = firstDayWeek - 1; i >= 0; i--) {
    dates.push({
      day: prevLastDate - i,
      date: new Date(year, month - 1, prevLastDate - i),
      isCurrentMonth: false,
      isToday: false
    })
  }
  
  const today = new Date()
  for (let i = 1; i <= lastDate; i++) {
    const date = new Date(year, month, i)
    dates.push({
      day: i,
      date: date,
      isCurrentMonth: true,
      isToday: date.toDateString() === today.toDateString()
    })
  }
  
  const remainingDays = 42 - dates.length
  for (let i = 1; i <= remainingDays; i++) {
    dates.push({
      day: i,
      date: new Date(year, month + 1, i),
      isCurrentMonth: false,
      isToday: false
    })
  }
  
  return dates
})

function hasActivity(date) {
  return props.activities.some(activity => {
    const activityDate = new Date(activity.started)
    return activityDate.toDateString() === date.toDateString()
  })
}

function previousMonth() {
  currentDate.value = new Date(
    currentDate.value.getFullYear(),
    currentDate.value.getMonth() - 1,
    1
  )
}

function nextMonth() {
  currentDate.value = new Date(
    currentDate.value.getFullYear(),
    currentDate.value.getMonth() + 1,
    1
  )
}

function handleDateClick(date) {
  emit('date-selected', date)
}
</script>

<style scoped>
.card-body {
  height: 600px;
  display: flex;
  flex-direction: column;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 3px;
  flex: 1;
}

.calendar-header {
  text-align: center;
  font-weight: 600;
  padding: 6px 0;
  color: #6c757d;
  font-size: 0.7rem;
  text-transform: uppercase;
}

.calendar-date {
  aspect-ratio: 1;
  border: 1px solid #e9ecef;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  transition: all 0.2s ease;
  background: white;
  min-height: 35px;
  max-height: 60px;
}

.calendar-date:hover {
  border-color: #0d6efd;
  background: #f8f9fa;
  transform: translateY(-1px);
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.calendar-date.other-month {
  color: #adb5bd;
  background: #f8f9fa;
}

.calendar-date.today {
  background: #e7f1ff;
  border-color: #0d6efd;
  font-weight: 600;
}

.calendar-date.has-activity {
  background: #d1f4e0;
  border-color: #28a745;
}

.date-number {
  font-size: 0.75rem;
  font-weight: 500;
}

.activity-indicator {
  width: 4px;
  height: 4px;
  background: #28a745;
  border-radius: 50%;
  position: absolute;
  bottom: 3px;
}
</style>
