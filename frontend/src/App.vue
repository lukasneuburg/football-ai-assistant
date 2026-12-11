```vue
<template>
  <div class="app">
    <header class="app-header">
      <div class="app-header-inner">
        <div class="brand">
          <div class="brand-icon">⚽</div>

          <div>
            <h1>F2 Trainingsdatenbank</h1>
            <p>Trainings planen · Übungen verwalten · Mannschaft entwickeln</p>
          </div>
        </div>

        <nav>
          <RouterLink to="/exercises">
            <span class="nav-icon">📋</span>
            Übungen
          </RouterLink>

          <RouterLink to="/trainings">
            <span class="nav-icon">🏃</span>
            Trainings
          </RouterLink>
        </nav>
      </div>
    </header>

    <main class="app-content">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.app {
  min-height: 100vh;
  background: #f5f7fa;
}

/* Header */

.app-header {
  background: #172033;
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
}

.app-header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 1.25rem 2rem 0;
}

/* Brand */

.brand {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.brand-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #2f80ed;
  border-radius: 12px;
  font-size: 1.6rem;
}

.brand h1 {
  margin: 0;
  font-size: 1.4rem;
  font-weight: 700;
}

.brand p {
  margin: 0.25rem 0 0;
  color: #aeb8c8;
  font-size: 0.85rem;
}

/* Navigation */

nav {
  display: flex;
  gap: 0.25rem;
  margin-top: 1.25rem;
}

nav a {
  display: flex;
  align-items: center;
  gap: 0.5rem;

  padding: 0.75rem 1.25rem;

  color: #aeb8c8;
  text-decoration: none;

  border-radius: 8px 8px 0 0;

  transition:
      background 0.15s ease,
      color 0.15s ease;
}

nav a:hover {
  color: white;
  background: #222d42;
}

nav a.router-link-active {
  color: #172033;
  background: #f5f7fa;
}

.nav-icon {
  font-size: 1rem;
}

/* Content */

.app-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2.5rem 2rem;
}

/* Mobile */

@media (max-width: 700px) {
  .app-header-inner {
    padding: 1rem 1rem 0;
  }

  .brand h1 {
    font-size: 1.15rem;
  }

  .brand p {
    display: none;
  }

  .brand-icon {
    width: 42px;
    height: 42px;
    font-size: 1.4rem;
  }

  nav a {
    flex: 1;
    justify-content: center;
    padding: 0.7rem;
  }

  .app-content {
    padding: 1.5rem 1rem;
  }
}
</style>
```
