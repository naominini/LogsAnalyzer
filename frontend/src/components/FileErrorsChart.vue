
<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import Chart from 'chart.js/auto'
import { statisticiEroriPeFisiere } from '../api/logApi'

const canvas = ref(null)
let grafic = null
const statistici = ref([])
const eroare = ref('')

async function incarcaStatistici() {
  try {
    statistici.value = await statisticiEroriPeFisiere()
    await nextTick()
    creeazaGrafic()
  } catch (e) {
    console.error('Eroare la încărcarea statisticilor:', e)
    eroare.value = 'Nu s-au putut încărca statisticile.'
  }
}

function creeazaGrafic() {
  if (grafic) {
    grafic.destroy()
  }

  if (!canvas.value || statistici.value.length === 0) {
    return
  }

  grafic = new Chart(canvas.value, {
    type: 'bar',
    data: {
      labels: statistici.value.map(stat => stat.fileName),
      datasets: [{
        label: 'Erori',
        data: statistici.value.map(stat => stat.total),
        backgroundColor: '#e57373',
        borderColor: '#d9534f',
        borderWidth: 1,
        borderRadius: 5
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      indexAxis: 'y',
      plugins: {
        legend: {
          display: false
        }
      },
      scales: {
        x: {
          beginAtZero: true,
          ticks: {
            precision: 0
          }
        }
      }
    }
  })
}

onMounted(() => {
  incarcaStatistici()
})

onBeforeUnmount(() => {
  if (grafic) {
    grafic.destroy()
  }
})
</script>

<template>
  <div class="chart-container">
    <p v-if="eroare">{{ eroare }}</p>
    <p v-else-if="statistici.length === 0">
      Nu există erori în fișierele încărcate.
    </p>
    <canvas v-else ref="canvas"></canvas>
  </div>
</template>

<style scoped>
.chart-container {
  position: relative;
  width: 100%;
  height: 300px;
  margin: 0 auto;
}
</style>
