
<script setup>
import { ref, computed } from 'vue'
import { statisticiFisier, intrariFisier, stergeFisier } from '../api/logApi'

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
const emit = defineEmits(['sters'])

const cautare = ref('')
const sortare = ref('data-desc')

const statistici = ref(null)
const fisierSelectat = ref(null)
const seIncarca = ref(false)
const eroare = ref('')

const intrari = ref([])
const nivelSelectat = ref('')
const pagina = ref(0)
const totalPagini = ref(0)
const seIncarcaIntrari = ref(false)
const eroareIntrari = ref('')
const seSterge = ref(false)
const eroareStergere = ref('')
const fisierDeSters = ref(null)
const eroareModalStergere = ref('')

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

function confirmaStergerea(fisier) {
  fisierDeSters.value = fisier
  eroareModalStergere.value = ''
}

function anuleazaStergerea() {
  if (seSterge.value) return

  fisierDeSters.value = null
  eroareModalStergere.value = ''
}

async function sterge() {
  if (!fisierDeSters.value) return

  const fisier = fisierDeSters.value

  seSterge.value = true
  eroareModalStergere.value = ''

  try {
    await stergeFisier(fisier.id)

    if (fisierSelectat.value?.id === fisier.id) {
      inchideStatistici()
    }

    emit('sters', fisier.id)
    fisierDeSters.value = null
  } catch (error) {
    eroareModalStergere.value = 'Fișierul nu a putut fi șters.'
  } finally {
    seSterge.value = false
  }
}

async function afiseazaStatistici(fisier) {
  eroare.value = ''
  statistici.value = null
  fisierSelectat.value = fisier

  intrari.value = []
  nivelSelectat.value = ''
  pagina.value = 0
  totalPagini.value = 0
  eroareIntrari.value = ''

  seIncarca.value = true

  try {
    statistici.value = await statisticiFisier(fisier.id)
  } catch (error) {
    eroare.value = 'Nu s-au putut încărca statisticile.'
  } finally {
    seIncarca.value = false
  }

  await incarcaIntrari()
}

async function incarcaIntrari() {
  if (!fisierSelectat.value) return

  seIncarcaIntrari.value = true
  eroareIntrari.value = ''

  try {
    const rezultat = await intrariFisier(
        fisierSelectat.value.id,
        nivelSelectat.value,
        pagina.value,
        20
    )

    intrari.value = rezultat.content
    totalPagini.value = rezultat.totalPages
  } catch (error) {
    eroareIntrari.value = 'Nu s-au putut încărca intrările din fișier.'
  } finally {
    seIncarcaIntrari.value = false
  }
}

function schimbaNivel(nivel) {
  nivelSelectat.value = nivel
  pagina.value = 0
  incarcaIntrari()
}

function schimbaPagina(nouaPagina) {
  if (nouaPagina < 0 || nouaPagina >= totalPagini.value) return

  pagina.value = nouaPagina
  incarcaIntrari()
}

function inchideStatistici() {
  fisierSelectat.value = null
  statistici.value = null
  eroare.value = ''
}
</script>

<template>
  <div class="card" :class="{ 'full-list-card': limita === null }">
    <h2>{{ titlu }}</h2>

    <p v-if="eroareStergere" class="error">
      {{ eroareStergere }}
    </p>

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

    <div v-else class="table-container">
      <table>
        <thead>
        <tr>
          <th>Nr.</th>
          <th>Nume</th>
          <th>Data încărcării</th>
          <th>Statistici</th>
          <th>Acțiuni</th>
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
          <td>
            <button
                class="delete-button"
                :disabled="seSterge"
                @click="confirmaStergerea(f)"
            >
              Șterge
            </button>
          </td>
        </tr>
        </tbody>
      </table>
    </div>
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
        <div class="entries-section">
          <h3>Intrări în fișier</h3>

          <div class="entries-filter">
            <button
                :class="{ active: nivelSelectat === '' }"
                @click="schimbaNivel('')"
            >
              Toate
            </button>

            <button
                v-for="nivel in ['ERROR', 'WARN', 'INFO', 'DEBUG', 'OTHER']"
                :key="nivel"
                :class="{ active: nivelSelectat === nivel }"
                @click="schimbaNivel(nivel)"
            >
              {{ nivel }}
            </button>
          </div>

          <p v-if="seIncarcaIntrari">Se încarcă intrările...</p>
          <p v-else-if="eroareIntrari" class="error">{{ eroareIntrari }}</p>
          <p v-else-if="intrari.length === 0">
            Nu există intrări pentru acest filtru.
          </p>

          <div v-else class="entries-list">
            <div
                v-for="(intrare, index) in intrari"
                :key="index"
                class="entry"
                :class="'entry-' + intrare.level.toLowerCase()"
            >
              <div class="entry-header">
                <strong>
                  {{ intrare.level }}
                  <span v-if="intrare.originalLevel && intrare.originalLevel !== intrare.level">
                    ({{ intrare.originalLevel }})
                  </span>
                </strong>
                <span>{{ new Date(intrare.timestamp).toLocaleString('ro-RO') }}</span>
              </div>

              <p>{{ intrare.message }}</p>
            </div>
          </div>

          <div v-if="totalPagini > 1" class="pagination">
            <button
                :disabled="pagina === 0"
                @click="schimbaPagina(pagina - 1)"
            >
              Anterior
            </button>

            <span>Pagina {{ pagina + 1 }} din {{ totalPagini }}</span>

            <button
                :disabled="pagina >= totalPagini - 1"
                @click="schimbaPagina(pagina + 1)"
            >
              Următoarea
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div
      v-if="fisierDeSters"
      class="modal-overlay"
      @click.self="anuleazaStergerea"
  >
    <div class="modal delete-modal">
      <h2>Ștergere fișier</h2>

      <p>
        Sigur dorești să ștergi fișierul
        <strong>{{ fisierDeSters.fileName }}</strong>?
      </p>

      <p class="delete-warning">
        Această acțiune este permanentă și toate intrările asociate
        fișierului vor fi șterse.
      </p>

      <p v-if="eroareModalStergere" class="error">
        {{ eroareModalStergere }}
      </p>

      <div class="delete-actions">
        <button
            class="cancel-button"
            :disabled="seSterge"
            @click="anuleazaStergerea"
        >
          Anulează
        </button>

        <button
            class="delete-button"
            :disabled="seSterge"
            @click="sterge"
        >
          {{ seSterge ? 'Se șterge...' : 'Șterge' }}
        </button>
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
  background-color: #ffffff;
  color: #333333;
}

thead {
  background-color: #eef1f6;
}

th {
  background-color: #eef1f6;
  color: #374151;
  font-weight: 600;
}

th, td {
  text-align: left;
  padding: 14px 16px;
  border: 1px solid #e1e5eb;
}

tbody tr {
  background-color: #ffffff;
}

tbody tr:nth-child(even) {
  background-color: #f8f9fc;
}

tbody tr:hover {
  background-color: #f0f4fb;
}

td:nth-child(1) {
  color: #64748b;
  font-weight: 600;
}

td:nth-child(2) {
  color: #222222;
  font-weight: 500;
}

td button {
  background-color: #edf2ff;
  color: #3659a5;
  border: 1px solid #d5def5;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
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

.full-list-card {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.full-list-card h2 {
  flex-shrink: 0;
  margin-top: 0;
}

.full-list-card .filtre {
  flex-shrink: 0;
}

.table-container {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: auto;
}

.table-container thead {
  position: sticky;
  top: 0;
  z-index: 2;
}

.table-container th {
  background: #eef1f6;
}

/* Secțiunea intrărilor */
.entries-section {
  margin-top: 28px;
  padding-top: 18px;
  border-top: 1px solid #e1e5eb;
}

.entries-filter {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.entries-filter button {
  background: #edf2ff;
  color: #3659a5;
  border: 1px solid #d5def5;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
}

.entries-filter button:hover {
  background: #dce6fc;
}

.entries-filter button.active {
  background: #6486c5;
  color: white;
  border-color: #6486c5;
}

/* Lista mesajelor */
.entries-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.entry {
  background: white;
  padding: 14px;
  border: 1px solid #e1e5eb;
  border-left: 4px solid #94a3b8;
  border-radius: 8px;
}

.entry-error {
  border-left-color: #dc5555;
}

.entry-warn {
  border-left-color: #e5a33b;
}

.entry-info {
  border-left-color: #36a2eb;
}

.entry-debug {
  border-left-color: #6486c5;
}

.entry-other {
  border-left-color: #94a3b8;
}

.entry-header {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.entry-header strong {
  color: #374151;
  font-size: 12px;
}

.entry-header span {
  color: #9ca3af;
  font-size: 12px;
}

.entry p {
  margin: 0;
  color: #333;
  font-size: 13px;
  line-height: 1.5;
  overflow-wrap: anywhere;
}

/* Paginare */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 18px;
}

.pagination button {
  background: #edf2ff;
  color: #3659a5;
  border: 1px solid #d5def5;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
}

.pagination button:hover:not(:disabled) {
  background: #dce6fc;
}

.pagination button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pagination span {
  color: #64748b;
  font-size: 13px;
}

.delete-button {
  background-color: #fff0f0;
  color: #c03939;
  border: 1px solid #f0caca;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
}

.delete-button:hover:not(:disabled) {
  background-color: #fce0e0;
}

.delete-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.delete-modal h2 {
  margin-top: 0;
}

.delete-modal p {
  line-height: 1.5;
}

.delete-warning {
  color: #c03939;
  font-size: 13px;
}

.delete-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 24px;
}

.cancel-button {
  background: #edf1f5;
  color: #374151;
  border: 1px solid #d5dbe3;
  padding: 8px 14px;
  border-radius: 6px;
  cursor: pointer;
}

.cancel-button:hover:not(:disabled) {
  background: #e1e6ed;
}
</style>
