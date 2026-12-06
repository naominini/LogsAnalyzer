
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
  <div class="admin-page">
    <h2>Panou de administrare</h2>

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

    <div class="users-card">
      <h3>Gestionare utilizatori</h3>

      <p v-if="seIncarca">Se încarcă utilizatorii...</p>
      <p v-else-if="eroare">{{ eroare }}</p>
      <p v-else-if="utilizatoriAfisati.length === 0">Nu există utilizatori.</p>

      <div v-else class="table-container">
        <table>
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
            <td>
              <span class="role">{{ u.role }}</span>
            </td>
            <td>
                <span :class="u.enabled ? 'status-active' : 'status-disabled'">
                  {{ u.enabled ? 'Activ' : 'Dezactivat' }}
                </span>
            </td>
            <td>
              <div class="actions">
                <button @click="modificaStatus(u.id)">
                  {{ u.enabled ? 'Dezactivează' : 'Activează' }}
                </button>

                <button @click="modificaRol(u.id, u.role === 'USER' ? 'ADMIN' : 'USER')">
                  Schimbă în {{ u.role === 'USER' ? 'ADMIN' : 'USER' }}
                </button>

                <button class="delete-button" @click="sterge(u.id)">
                  Șterge
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
  flex: 1;
  overflow-y: auto;
}

.admin-page > h2 {
  margin: 8px 0;
  color: #252b35;
}

.statistici {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.statistica {
  background: white;
  padding: 14px 18px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.statistica h3 {
  margin: 0 0 6px;
  font-size: 14px;
  font-weight: 500;
  color: #6b7280;
  text-align: center;
}

.statistica p {
  margin: 0;
  font-size: 25px;
  font-weight: 700;
  color: #252b35;
  text-align: center;
}

.users-card {
  background: white;
  padding: 18px;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.users-card h3 {
  margin: 0 0 16px;
  font-size: 16px;
  color: #252b35;
}

.table-container {
  width: 100%;
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  text-align: left;
  padding: 12px;
  border-bottom: 1px solid #e5e7eb;
  font-size: 13px;
}

th {
  background: #eef1f6;
  color: #454b54;
  font-weight: 600;
}

tbody tr:hover {
  background: #f8f9fc;
}

.role {
  background: #eef2ff;
  color: #405fa8;
  padding: 4px 9px;
  border-radius: 5px;
  font-size: 12px;
  font-weight: 600;
}

.status-active {
  color: #25834a;
  font-weight: 600;
}

.status-disabled {
  color: #c0392b;
  font-weight: 600;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.actions button {
  background: #eef2ff;
  color: #405fa8;
  border: 1px solid #dfe6fb;
  padding: 6px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.actions button:hover {
  background: #dfe7ff;
}

.actions .delete-button {
  background: #fff0f0;
  color: #c0392b;
  border-color: #f5d0d0;
}

.actions .delete-button:hover {
  background: #ffe0e0;
}

@media (max-width: 800px) {
  .statistici {
    grid-template-columns: 1fr;
  }
}
</style>
