
<script setup>
import { ref, computed } from 'vue'
import { statisticiFisier } from '../api/logApi'

const props = defineProps({
  fisiere: Array,
  limita: {
    type: Number,
    default: null
  },
  titlu: {
    type: String,
    default: 'Fișiere încărcate'
  }
})

const cautare = ref('')
const sortare = ref('data-desc')

const statistici = ref(null)
const fisierSelectat = ref(null)
const seIncarca = ref(false)
const eroare = ref('')

const fisiereAfisate = computed(() => {
  let rezultat = [...props.fisiere]

  if (cautare.value.trim()) {
    rezultat = rezultat.filter(f =>
        f.fileName.toLowerCase().includes(cautare.value.toLowerCase())
    )
  }

  if (sortare.value === 'id-asc') {
    rezultat.sort((a, b) => a.id - b.id)
  } else if (sortare.value === 'id-desc') {
    rezultat.sort((a, b) => b.id - a.id)
  } else if (sortare.value === 'nume-asc') {
    rezultat.sort((a, b) => a.fileName.localeCompare(b.fileName))
  } else if (sortare.value === 'nume-desc') {
    rezultat.sort((a, b) => b.fileName.localeCompare(a.fileName))
  } else if (sortare.value === 'data-asc') {
    rezultat.sort((a, b) => new Date(a.uploadDate) - new Date(b.uploadDate))
  } else if (sortare.value === 'data-desc') {
    rezultat.sort((a, b) => new Date(b.uploadDate) - new Date(a.uploadDate))
  }

  if (props.limita !== null) {
    rezultat = rezultat.slice(0, props.limita)
  }

  return rezultat
})

async function afiseazaStatistici(fisier) {
  eroare.value = ''
  statistici.value = null
  fisierSelectat.value = fisier
  seIncarca.value = true

  try {
    statistici.value = await statisticiFisier(fisier.id)
  } catch (error) {
    eroare.value = 'Nu s-au putut încărca statisticile.'
  } finally {
    seIncarca.value = false
  }
}

function inchideStatistici() {
  fisierSelectat.value = null
  statistici.value = null
  eroare.value = ''
}
</script>

<template>
  <div class="card">
    <h2>{{ titlu }}</h2>

    <div v-if="limita === null" class="filtre">
      <input
          v-model="cautare"
          type="text"
          placeholder="Caută după numele fișierului..."
      />

      <select v-model="sortare">
        <option value="data-desc">Data: cele mai noi</option>
        <option value="data-asc">Data: cele mai vechi</option>
        <option value="id-asc">ID: crescător</option>
        <option value="id-desc">ID: descrescător</option>
        <option value="nume-asc">Nume: A-Z</option>
        <option value="nume-desc">Nume: Z-A</option>
      </select>
    </div>

    <p v-if="fisiereAfisate.length === 0">
      {{ cautare ? 'Nu există fișiere care corespund căutării.' : 'Niciun fișier încă.' }}
    </p>

    <table v-else>
      <thead>
      <tr>
        <th>Nr.</th>
        <th>Nume</th>
        <th>Data încărcării</th>
        <th>Statistici</th>
      </tr>
      </thead>

      <tbody>
      <tr v-for="(f, index) in fisiereAfisate" :key="f.id">
        <td>{{ f.id }}</td>
        <td>{{ f.fileName }}</td>
        <td>{{ new Date(f.uploadDate).toLocaleString('ro-RO') }}</td>
        <td>
          <button @click="afiseazaStatistici(f)">
            Vezi statistici
          </button>
        </td>
      </tr>
      </tbody>
    </table>
  </div>

  <div v-if="fisierSelectat" class="modal-overlay" @click.self="inchideStatistici">
    <div class="modal">
      <button class="close-button" @click="inchideStatistici">✕</button>

      <h2>Statistici fișier</h2>
      <p class="file-name">{{ fisierSelectat.fileName }}</p>

      <p v-if="seIncarca">Se încarcă statisticile...</p>
      <p v-else-if="eroare" class="error">{{ eroare }}</p>

      <div v-else-if="statistici">
        <div class="summary">
          <div class="stat-card">
            <span>Număr total de intrări</span>
            <strong>
              {{ statistici.reduce((s, item) => s + item.total, 0) }}
            </strong>
          </div>

          <div class="stat-card">
            <span>Niveluri detectate</span>
            <strong>{{ statistici.length }}</strong>
          </div>
        </div>

        <h3>Distribuția nivelurilor</h3>

        <div v-if="statistici.length === 0">
          Nu există intrări în acest fișier.
        </div>

        <div v-for="stat in statistici" :key="stat.level" class="level-row">
          <div class="level-info">
            <strong>{{ stat.level }}</strong>
            <span>{{ stat.total }}</span>
          </div>

          <div class="bar-background">
            <div
                class="bar"
                :style="{
                width: (stat.total / Math.max(...statistici.map(s => s.total)) * 100) + '%'
              }"
            ></div>
          </div>
        </div>
      </div>
    </div>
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

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  z-index: 1000;
}

.modal {
  position: relative;
  background: white;
  color: #222;
  padding: 28px;
  border-radius: 12px;
  width: 100%;
  max-width: 550px;
  max-height: 85vh;
  overflow-y: auto;
}

.close-button {
  position: absolute;
  top: 14px;
  right: 14px;
  border: none;
  background: none;
  font-size: 20px;
  cursor: pointer;
}

.file-name {
  color: #666;
  overflow-wrap: anywhere;
}

.summary {
  display: flex;
  gap: 16px;
  margin: 24px 0;
}

.stat-card {
  flex: 1;
  background: #f2f2f2;
  padding: 16px;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.stat-card strong {
  font-size: 28px;
}

.level-row {
  margin: 16px 0;
}

.level-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.bar-background {
  height: 12px;
  background: #e5e5e5;
  border-radius: 8px;
  overflow: hidden;
}

.bar {
  height: 100%;
  background: #6486c5;
  border-radius: 8px;
}

.error {
  color: red;
}

.filtre {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.filtre input,
.filtre select {
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 6px;
}

.filtre input {
  flex: 1;
  min-width: 0;
}
</style>
