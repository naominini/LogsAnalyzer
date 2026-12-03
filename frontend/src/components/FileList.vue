
<script setup>
defineProps({ fisiere: Array })
</script>

<template>
  <div class="card">
    <h2>Fișiere încărcate</h2>
    <p v-if="fisiere.length === 0">Niciun fișier încă.</p>
    <table v-else>
      <thead>
      <tr>
        <th>Nr.</th>
        <th>Nume</th>
        <th>Data încărcării</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="(f, index) in fisiere" :key="f.id">
        <td>{{ index + 1 }}</td>
        <td>{{ f.fileName }}</td>
        <td>{{ new Date(f.uploadDate).toLocaleString('ro-RO') }}</td>
      </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.card { background: white; padding: 16px; border-radius: 8px; }
table { width: 100%; border-collapse: collapse; }
th, td { text-align: left; padding: 8px; border-bottom: 1px solid #eee; }
</style>
