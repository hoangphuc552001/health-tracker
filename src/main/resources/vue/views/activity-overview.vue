<template id="activity-overview">
  <div>
    <div>
      <ul class="activity-overview-list">
        <li v-for="activity in activities">
          <a :href="`/activities/${activity.id}`">{{activity.description}} - {{activity.duration}} hours ({{activity.calories}} calories)</a>
        </li>
      </ul>
    </div>
  </div>
</template>
<script>
app.component("activity-overview", {
  template: "#activity-overview",
  data: () => ({
    activities: [],
  }),
  created() {
    this.fetchActivities();
  },
  methods: {
    fetchActivities: function () {
      axios.get("/api/v1/activities")
          .then(res => this.activities = res.data)
          .catch(() => alert("Error while fetching activities"));
    }
  }
});
</script>

