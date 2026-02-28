<template id="activity-detail">
  <div>
    <form v-if="activity">
      <label class="col-form-label">Activity ID: </label>
      <input class="form-control" :value="activity.id" name="id" type="number" readonly/><br>
      <label class="col-form-label">Description: </label>
      <input class="form-control" :value="activity.description" name="description" type="text" readonly/><br>
      <label class="col-form-label">Duration (hours): </label>
      <input class="form-control" :value="activity.duration" name="duration" type="number" readonly/><br>
      <label class="col-form-label">Calories: </label>
      <input class="form-control" :value="activity.calories" name="calories" type="number" readonly/><br>
      <label class="col-form-label">Started: </label>
      <input class="form-control" :value="formatDate(activity.started)" name="started" type="text" readonly/><br>
      <label class="col-form-label">User ID: </label>
      <input class="form-control" :value="activity.userId" name="userId" type="number" readonly/><br>
    </form>
    <dt v-if="activity">
      <br>
      <a :href="`/users/${activity.userId}/activities`">View All Activities for User</a>
    </dt>
  </div>
</template>

<script>
app.component("activity-detail", {
  template: "#activity-detail",
  data: () => ({
    activity: null
  }),
  created: function () {
    const activityId = this.$javalin.pathParams["activity-id"];
    console.log(activityId)
    const url = `/api/v1/activities/${activityId}`
    axios.get(url)
        .then(res => this.activity = res.data)
        .catch(() => alert("Error while fetching activity " + activityId));
  },
  methods: {
    formatDate: function(dateString) {
      if (!dateString) return "";
      const date = new Date(dateString);
      return date.toLocaleString();
    }
  }
});
</script>

