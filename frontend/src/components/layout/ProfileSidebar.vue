<template>
  <aside class="profile-sidebar bg-light border-end">
    <nav class="sidebar-nav">
      <ul class="nav flex-column">
        <li class="nav-item">
          <router-link to="/profile" class="nav-link" active-class="active">
            <i class="bi bi-person-circle me-2"></i>
            My Profile
          </router-link>
        </li>
        <li class="nav-item">
          <router-link to="/stats" class="nav-link" active-class="active">
            <i class="bi bi-speedometer me-2"></i>
            My Stats
          </router-link>
        </li>
      </ul>
    </nav>
  </aside>
</template>

<script setup>
</script>

<style scoped>
.profile-sidebar {
  width: 250px;
  min-height: calc(100vh - 56px);
  padding: 20px 0;
  position: sticky;
  top: 56px;
}

.sidebar-nav {
  padding: 0 10px;
}

.nav-link {
  color: #333;
  padding: 12px 20px;
  border-radius: 8px;
  margin-bottom: 5px;
  transition: all 0.2s;
  font-weight: 500;
}

.nav-link:hover {
  background-color: #e9ecef;
  color: #000;
}

.nav-link.active {
  background-color: #0d6efd;
  color: white;
}

.nav-link.active:hover {
  background-color: #0b5ed7;
}

.nav-link i {
  font-size: 18px;
}
</style>
