<template>
  <div class="card shadow-sm">
    <div class="card-body">
      <div class="d-flex justify-content-between mb-3">
        <button class="btn btn-sm" @click="changeMonth(-1)">
          <i class="bi bi-chevron-left"></i>
        </button>
        <h5 class="mb-0">{{ monthYear }}</h5>
        <button class="btn btn-sm" @click="changeMonth(1)">
          <i class="bi bi-chevron-right"></i>
        </button>
      </div>

      <div class="calendar-grid">
        <div v-for="day in ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']" :key="day">
          {{ day }}
        </div>

        <div
            v-for="(date, i) in dates"
            :key="i"
            class="calendar-date"
            :class="getDateClass(date)"
            @click="$emit('date-selected', date.date)"
        >
          <span>{{ date.day }}</span>
          <span v-if="hasActivity(date.date)"></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, computed} from 'vue'

const props = defineProps({
  activities: {type: Array, default: () => []}
})

defineEmits(['date-selected'])

const currentDate = ref(new Date())

const monthYear = computed(() =>
    currentDate.value.toLocaleDateString('en-US', {month: 'long', year: 'numeric'})
)

const dates = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()
  const firstDay = new Date(year, month, 1).getDay()
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const daysInPrevMonth = new Date(year, month, 0).getDate()
  const today = new Date().toDateString()
  const allDates = []
  for (let i = firstDay - 1; i >= 0; i--) {
    allDates.push({
      day: daysInPrevMonth - i,
      date: new Date(year, month - 1, daysInPrevMonth - i),
      isCurrentMonth: false,
      isToday: false
    })
  }
  for (let i = 1; i <= daysInMonth; i++) {
    const date = new Date(year, month, i)
    allDates.push({
      day: i,
      date,
      isCurrentMonth: true,
      isToday: date.toDateString() === today
    })
  }
  const remaining = 6 * 7 - allDates.length
  for (let i = 1; i <= remaining; i++) {
    allDates.push({
      day: i,
      date: new Date(year, month + 1, i),
      isCurrentMonth: false,
      isToday: false
    })
  }
  return allDates
})

const hasActivity = (date) =>
    props.activities.some(a => new Date(a.started).toDateString() === date.toDateString())

const getDateClass = (date) => ({
  'other-month': !date.isCurrentMonth,
  'today': date.isToday,
  'has-activity': hasActivity(date.date)
})

const changeMonth = (delta) => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() + delta, 1)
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
  flex: 1;
}

.calendar-date:hover {
  cursor: pointer;
  background: #f1f3f5;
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
</style>