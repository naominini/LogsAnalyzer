<script setup>
import { ref, onMounted } from 'vue'
import { listaUtilizatori } from '../api/adminApi'

const utilizatori = ref([])
const eroare = ref('')
const seIncarca = ref(false)

async function incarcaUtilizatori() {
  seIncarca.value = true
  eroare.value = ''

  try {
    utilizatori.value = await listaUtilizatori()
  } catch (e) {
    eroare.value = 'Nu s-au putut încărca utilizatorii.'
  } finally {
    seIncarca.value = false
  }
}

onMounted(incarcaUtilizatori)
</script>

<template>
  <div class="card">
    <h2>Administrare utilizatori</h2>

    <p v-if="seIncarca">Se încarcă utilizatorii...</p>
    <p v-else-if="eroare">{{ eroare }}</p>
    <p v-else-if="utilizatori.length === 0">Nu există utilizatori.</p>

    <table v-else>
      <thead>
      <tr>
        <th>ID</th>
        <th>Email</th>
        <th>Rol</th>
        <th>Status</th>
      </tr>
      </thead>

      <tbody>
      <tr v-for="u in utilizatori" :key="u.id">
        <td>{{ u.id }}</td>
        <td>{{ u.email }}</td>
        <td>{{ u.role }}</td>
        <td>{{ u.enabled ? 'Activ' : 'Dezactivat' }}</td>
      </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.card {
  background: white;
  padding: 16px;
  border-radius: 8px;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  text-align: left;
  padding: 8px;
  border-bottom: 1px solid #eee;
}
</style>