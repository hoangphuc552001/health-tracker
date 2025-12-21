<template>
  <div class="py-4">
    <div class="container px-4">
      <h1 class="mb-4">
        <i class="bi bi-trophy me-2"></i>
        Campaigns & Leaderboard</h1>
      <div class="row">
        <div class="col-md-6">
          <div class="card shadow-sm h-100">
            <div class="card-header bg-primary text-white">
              <h5 class="mb-0"><i class="bi bi-flag-fill me-2"></i>All Campaigns</h5>
            </div>
            <div class="card-body p-0">
              <div class="table-responsive">
                <table class="table table-hover mb-0">
                  <thead class="table-light">
                    <tr>
                      <th scope="col">ID</th>
                      <th scope="col">Name</th>
                      <th scope="col">Dates</th>
                      <th scope="col">Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr 
                      v-for="campaign in campaigns" 
                      :key="campaign.id" 
                      style="cursor: pointer;"
                      :class="{'table-active': selectedLeaderboardCampaignId === campaign.id}"
                      @click="handleRowClick(campaign, $event)"
                    >
                      <td class="fw-bold text-primary" @click.stop="openCampaignModal(campaign)">
                        <u>#{{ campaign.id }}</u>
                      </td>
                      <td>{{ campaign.campaignName }}</td>
                      <td>
                        <small class="d-block text-muted">Start: {{ formatDate(campaign.startDate) }}</small>
                        <small class="d-block text-muted">End: {{ formatDate(campaign.endDate) }}</small>
                      </td>
                      <td>
                        <span class="badge" :class="getStatusBadgeClass(campaign.status)">
                          {{ campaign.status }}
                        </span>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-6">
          <div class="card shadow-sm h-100">
            <div class="card-header bg-success text-white">
              <h5 class="mb-0">
                <i class="bi bi-trophy-fill me-2"></i>
                Leaderboard</h5>
            </div>
            <div class="card-body p-0">
              <div v-if="!selectedLeaderboardCampaignId" class="text-center p-5 text-muted">
                <i class="bi bi-trophy display-4 mb-3 d-block"></i>
                <p>Select a campaign from the left to view the leaderboard.</p>
              </div>
              <div v-else-if="leaderboard.length === 0" class="text-center p-5 text-muted">
                <p>No leaderboard data available for this campaign.</p>
              </div>
              <div v-else class="table-responsive">
                <table class="table table-striped mb-0">
                  <thead class="table-light">
                    <tr>
                      <th scope="col">Rank</th>
                      <th scope="col">User</th>
                      <th scope="col">Total Activities</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="entry in leaderboard" :key="entry.rank">
                      <td>
                        <span v-if="entry.rank <= 3" class="fs-5">
                          {{ getRankIcon(entry.rank) }}
                        </span>
                        <span v-else class="fw-bold">{{ entry.rank }}</span>
                      </td>
                      <td>
                        <div class="d-flex flex-column">
                          <span class="fw-medium">{{ entry.userName }}</span>
                          <small class="text-muted">{{ entry.userEmail }}</small>
                        </div>
                      </td>
                      <td class="fw-bold text-end pe-4">{{ entry.totalActivities }}</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="modal fade" id="campaignModal" tabindex="-1" aria-labelledby="campaignModalLabel" aria-hidden="true" ref="modalRef">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div v-if="modalCampaign" class="modal-header">
            <h5 class="modal-title" id="campaignModalLabel">{{ modalCampaign.campaignName }}</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div v-if="modalCampaign" class="modal-body">
            <p><strong>Description:</strong> {{ modalCampaign.description }}</p>
            <div class="row mb-3">
              <div class="col-6">
                <small class="text-muted">Start Date</small>
                <p>{{ formatDate(modalCampaign.startDate) }}</p>
              </div>
              <div class="col-6">
                <small class="text-muted">End Date</small>
                <p>{{ formatDate(modalCampaign.endDate) }}</p>
              </div>
            </div>
            <div class="alert alert-info" role="alert">
              Status: <strong>{{ modalCampaign.status }}</strong>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
            <button 
              type="button" 
              class="btn btn-primary" 
              @click="joinCampaign(modalCampaign.id)"
              :disabled="joining"
            >
              <span v-if="joining" class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>
              Join Campaign
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue';
import { Modal } from 'bootstrap';
import { leaderboardService } from '@/services/leaderboardService.js';
import {useAuthStore} from "@/stores/auth.js";
const authStore = useAuthStore();
const campaigns = ref([]);
const leaderboard = ref([]);
const selectedLeaderboardCampaignId = ref(null);
const modalCampaign = ref(null);
const joining = ref(false);
let bsModal = null;
const modalRef = ref(null);
onMounted(() => {
  fetchCampaigns();
  if (modalRef.value) {
    bsModal = new Modal(modalRef.value);
  }
});
const fetchCampaigns = async () => {
  try {
    const result = await leaderboardService.getCampaigns(authStore.token.value);
    if (result.success) {
      campaigns.value = result.data;
    } else {
      alert('Error fetching campaigns: ' + result.message);
    }
  } catch (error) {
    console.error('Error fetching campaigns:', error);
    alert('Error fetching campaigns: ' + error.message);
  }
};
const fetchLeaderboard = async (campaignId) => {
  selectedLeaderboardCampaignId.value = campaignId;
  leaderboard.value = [];
  try {
    const result = await leaderboardService.getLeaderboard(authStore.token.value, campaignId);
    if (result.success) {
      leaderboard.value = result.data;
    } else {
      alert('Error fetching leaderboard: ' + result.message);
    }
  } catch (error) {
    console.error('Error fetching leaderboard:', error);
  }
};
const joinCampaign = async (campaignId) => {
  joining.value = true;
  try {
    const result = await leaderboardService.joinCampaign(authStore.token.value, campaignId);
    if (result.success) {
      alert('Successfully joined the campaign!');
      bsModal.hide();
    } else {
      alert('Failed to join: ' + result.message);
    }
  } catch (error) {
    console.error('Error joining campaign:', error);
    alert('Error joining campaign: ' + error.message);
  } finally {
    joining.value = false;
  }
};
const handleRowClick = (campaign, event) => {
  fetchLeaderboard(campaign.id);
};
const openCampaignModal = (campaign) => {
  modalCampaign.value = campaign;
  bsModal.show();
};
const formatDate = (dateString) => {
  if (!dateString) return '';
  return new Date(dateString).toLocaleDateString();
};
const getStatusBadgeClass = (status) => {
  if (status === 'ACTIVE') return 'bg-success';
  if (status === 'COMPLETED') return 'bg-secondary';
  return 'bg-warning text-dark';
};
const getRankIcon = (rank) => {
  switch(rank) {
    case 1: return '🥇';
    case 2: return '🥈';
    case 3: return '🥉';
    default: return rank;
  }
};
</script>
<style scoped>
.table-hover tbody tr:hover {
  background-color: #e9ecef;
}
</style>

