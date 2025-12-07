<template>
  <div class="container mt-5">
    <div class="row">
      <div class="col-md-8 mx-auto">
        <h1 class="mb-4">My Profile</h1>

        <div v-if="loading" class="text-center py-5">
          <div class="spinner-border text-primary" role="status">
            <span class="visually-hidden">Loading...</span>
          </div>
          <p class="mt-3">Loading profile...</p>
        </div>

        <div v-if="error && !loading" class="alert alert-danger" role="alert">
          {{ error }}
        </div>

        <div v-if="successMessage" class="alert alert-success" role="alert">
          {{ successMessage }}
        </div>

        <div v-if="!loading" class="card shadow p-3 mb-5 bg-body rounded">
          <div class="card-body">
            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Name</label>
                </div>
                <div class="col-10">
                  <input type="text" class="form-control" v-model="profileData.name"/>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Birthday</label>
                </div>
                <div class="col-10">
                  <input type="date" class="form-control" v-model="profileData.birthday"/>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Gender</label>
                </div>
                <div class="col-10">
                  <select class="form-select" v-model="profileData.gender">
                    <option value="">Select gender</option>
                    <option value="MALE">Male</option>
                    <option value="FEMALE">Female</option>
                    <option value="OTHER">Other</option>
                  </select>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Weight</label>
                </div>
                <div class="col-10">
                  <input type="text" class="form-control" v-model="profileData.weight" placeholder="kg"/>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Height</label>
                </div>
                <div class="col-10">
                  <input type="text" class="form-control" v-model="profileData.height" placeholder="cm"/>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Location</label>
                </div>
                <div class="col-10">
                  <input type="text" class="form-control" v-model="profileData.location"
                         placeholder="America/Los_Angeles"/>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Primary Club</label>
                </div>
                <div class="col-10">
                  <input type="text" class="form-control" v-model="profileData.primaryClub"/>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Profile Bio</label>
                </div>
                <div class="col-10">
                  <textarea class="form-control" v-model="profileData.bio" rows="3"></textarea>
                </div>
              </div>
            </div>

            <div class="profile-field">
              <div class="row">
                <div class="col-2 text-start">
                  <label class="form-label">Body Fat %</label>
                </div>
                <div class="col-10">
                  <input type="text" class="form-control" v-model="profileData.bodyFat" placeholder="%"/>
                </div>
              </div>
            </div>

              <div class="profile-field">
                <div class="row">
                  <div class="col-2 text-start">
                    <label class="form-label">Heart Rate</label>
                  </div>
                  <div class="col-10">
                    <input type="text" class="form-control" v-model="profileData.heartRate" placeholder="bpm"/>
                  </div>
                </div>
              </div>

              <div class="text-center mt-4">
                <button class="btn btn-primary px-5" @click="saveProfile" :disabled="updating">
                  <span v-if="updating" class="spinner-border spinner-border-sm me-2" role="status"></span>
                  {{ updating ? 'Saving...' : 'Save Changes' }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import {useAuthStore} from '@/stores/auth'
import {userService} from '@/services/userService'
import {formatDate, formatDateForApi} from '@/utils/dateUtils'

const authStore = useAuthStore()

const profileData = ref({
  name: '',
  birthday: '',
  gender: '',
  location: '',
  primaryClub: '',
  height: '',
  weight: '',
  bio: '',
  bodyFat: '',
  heartRate: ''
})

const loading = ref(false)
const updating = ref(false)
const error = ref(null)
const successMessage = ref(null)

const fetchUserProfile = async () => {
  loading.value = true
  error.value = null
  try {
    const result = await userService.getMe(authStore.token.value)
    if (result.success) {
      const data = result.data
      const metrics = data?.runnerMetrics || {}

      profileData.value = {
        name: data.name || '',
        birthday: formatDate(metrics.dateOfBirth),
        gender: metrics.gender || '',
        location: metrics.location || '',
        primaryClub: metrics.primaryClub || '',
        weight: metrics.weightKg ? String(metrics.weightKg) : '',
        bio: metrics.profileBio || '',
        height: metrics.heightCm ? String(metrics.heightCm) : '',
        bodyFat: metrics.bodyFatPct ? String(metrics.bodyFatPct) : '',
        heartRate: metrics.heartRate ? String(metrics.heartRate) : ''
      }
    } else {
      error.value = result.message
      console.error('Failed to fetch user profile:', result.message)
    }
  } catch (err) {
    error.value = 'An error occurred while fetching profile'
    console.error('Error fetching user profile:', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchUserProfile()
})

const saveProfile = async () => {
  updating.value = true
  error.value = null
  successMessage.value = null
  
  try {
    const updateData = {
      name: profileData.value.name,
      dateOfBirth: formatDateForApi(profileData.value.birthday),
      gender: profileData.value.gender,
      heightCm: profileData.value.height ? Number(profileData.value.height) : null,
      weightKg: profileData.value.weight ? Number(profileData.value.weight) : null,
      bodyFatPct: profileData.value.bodyFat ? Number(profileData.value.bodyFat) : null,
      heartRate: profileData.value.heartRate ? Number(profileData.value.heartRate) : null,
      location: profileData.value.location,
      primaryClub: profileData.value.primaryClub,
      profileBio: profileData.value.bio
    }

    const result = await userService.updateUser(authStore.token.value, updateData)
    
    if (result.success) {
      successMessage.value = 'Profile updated successfully!'
      await fetchUserProfile()
      
      setTimeout(() => {
        successMessage.value = null
      }, 3000)
    } else {
      error.value = result.message || 'Failed to update profile'
    }
  } catch (err) {
    error.value = 'An error occurred while updating profile'
    console.error('Error updating profile:', err)
  } finally {
    updating.value = false
  }
}
</script>

<style scoped>
.profile-field {
  padding: 15px 0;
  border-bottom: 1px solid #e0e0e0;
}


.profile-field label {
  font-weight: 500;
  color: #666;
  padding-top: 8px;
}

.card {
  border: none;
  border-radius: 8px;
}
</style>
