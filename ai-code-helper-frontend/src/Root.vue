<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'Root'
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: #f0f0f0;
}

#app {
  height: 100vh;
  display: flex;
  flex-direction: column;
}
</style>
