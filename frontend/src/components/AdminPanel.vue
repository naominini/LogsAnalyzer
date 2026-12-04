<script setup>
import { ref, onMounted, computed } from 'vue'
import {
  listaUtilizatori,
  schimbaStatus,
  schimbaRol,
  stergeUtilizator,
  statisticiGenerale
} from '../api/adminApi'

const utilizatori = ref([])
const eroare = ref('')
const seIncarca = ref(false)
const emailCurent = localStorage.getItem('email')
const statistici = ref(null)

const utilizatoriAfisati = computed(() =>
    utilizatori.value.filter(u => u.email !== emailCurent)
)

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
async function modificaStatus(id) {
  await schimbaStatus(id)
  await incarcaUtilizatori()
}

async function modificaRol(id, rol) {
  await schimbaRol(id, rol)
  await incarcaUtilizatori()
}

async function sterge(id) {
  if (!confirm('Sigur vrei sa ștergi acest utilizator și toate datele sale?')) {
    return
  }

  await stergeUtilizator(id)
  await incarcaUtilizatori()
}

async function incarcaStatistici() {
  try {
    statistici.value = await statisticiGenerale()
  } catch (e) {
    eroare.value = 'Nu s-au putut încărca statisticile.'
  }
}

onMounted(() => {
  incarcaUtilizatori()
  incarcaStatistici()
})
</script>

<template>
  <div class="card">
    <h2>Administrare utilizatori</h2>

    <div v-if="statistici" class="statistici">
      <div class="statistica">
        <h3>Utilizatori</h3>
        <p>{{ statistici.utilizatori }}</p>
      </div>

      <div class="statistica">
        <h3>Fișiere încărcate</h3>
        <p>{{ statistici.fisiere }}</p>
      </div>

      <div class="statistica">
        <h3>Intrări în loguri</h3>
        <p>{{ statistici.intrari }}</p>
      </div>
    </div>

    <p v-if="seIncarca">Se încarcă utilizatorii...</p>
    <p v-else-if="eroare">{{ eroare }}</p>
    <p v-else-if="utilizatoriAfisati.length === 0">Nu există utilizatori.</p>

    <table v-else>
      <thead>
      <tr>
        <th>ID</th>
        <th>Email</th>
        <th>Rol</th>
        <th>Status</th>
        <th>Acțiuni</th>
      </tr>
      </thead>

      <tbody>
      <tr v-for="u in utilizatoriAfisati" :key="u.id">
        <td>{{ u.id }}</td>
        <td>{{ u.email }}</td>
        <td>{{ u.role }}</td>
        <td>{{ u.enabled ? 'Activ' : 'Dezactivat' }}</td>
        <td>
          <button @click="modificaStatus(u.id)">
            {{ u.enabled ? 'Dezactivează' : 'Activează' }}
          </button>

          <button @click="modificaRol(u.id, u.role === 'USER' ? 'ADMIN' : 'USER')">
            Schimbă în {{ u.role === 'USER' ? 'ADMIN' : 'USER' }}
          </button>

          <button
              v-if="u.email !== emailCurent"
              @click="sterge(u.id)"
          >
            Șterge
          </button>
        </td>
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
.statistici {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.statistica {
  flex: 1;
  background: #f3f4f6;
  padding: 16px;
  border-radius: 8px;
}

.statistica h3 {
  margin-top: 0;
  font-size: 19px;
  text-align: center;
}

.statistica p {
  font-size: 28px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 0;
}
</style>