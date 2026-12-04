
<script setup>
import { ref } from 'vue'
import { statisticiFisier } from '../api/logApi'

defineProps({ fisiere: Array })

const statistici = ref({})
const seIncarca = ref(null)
const eroare = ref('')

async function afiseazaStatistici(id) {
  eroare.value = ''
  seIncarca.value = id

  try {
    statistici.value[id] = await statisticiFisier(id)
  } catch (error) {
    eroare.value = 'Nu s-au putut încărca statisticile.'
  } finally {
    seIncarca.value = null
  }
}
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
        <th>Statistici</th>
      </tr>
      </thead>

      <tbody>
      <template v-for="(f, index) in fisiere" :key="f.id">
        <tr>
          <td>{{ index + 1 }}</td>
          <td>{{ f.fileName }}</td>
          <td>{{ new Date(f.uploadDate).toLocaleString('ro-RO') }}</td>
          <td>
            <button
                @click="afiseazaStatistici(f.id)"
                :disabled="seIncarca === f.id"
            >
              {{ seIncarca === f.id ? 'Se încarcă...' : 'Vezi statistici' }}
            </button>
          </td>
        </tr>

        <tr v-if="statistici[f.id]">
          <td colspan="4">
            <strong>Număr intrări:</strong>
            {{ statistici[f.id].length ?? statistici[f.id].total ?? '—' }}

            <div v-for="stat in statistici[f.id].distributie ?? statistici[f.id]"
                 :key="stat.level">
              {{ stat.level }}: {{ stat.total }}
            </div>
          </td>
        </tr>
      </template>
      </tbody>
    </table>

    <p v-if="eroare" style="color: red">{{ eroare }}</p>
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
