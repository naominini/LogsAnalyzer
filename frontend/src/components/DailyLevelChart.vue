
<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import Chart from 'chart.js/auto'
import { statisticiZilnicePeNivel } from '../api/logApi'

const canvas = ref(null)
let grafic = null
const statistici = ref([])
const eroare = ref('')

async function incarcaStatistici() {
  try {
    statistici.value = await statisticiZilnicePeNivel()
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

  const date = [...new Set(statistici.value.map(stat => stat.data))].sort()

  const erori = date.map(data => {
    const rezultat = statistici.value.find(
        stat => stat.data === data && stat.level === 'ERROR'
    )
    return rezultat ? rezultat.total : 0
  })

  const avertismente = date.map(data => {
    const rezultat = statistici.value.find(
        stat => stat.data === data && stat.level === 'WARN'
    )
    return rezultat ? rezultat.total : 0
  })

  grafic = new Chart(canvas.value, {
    type: 'line',
    data: {
      labels: date,
      datasets: [
        {
          label: 'ERROR',
          data: erori,
          borderColor: '#e57373',
          backgroundColor: 'rgba(229, 115, 115, 0.15)',
          tension: 0.3
        },
        {
          label: 'WARN',
          data: avertismente,
          borderColor: '#f0ad4e',
          backgroundColor: 'rgba(240, 173, 78, 0.15)',
          tension: 0.3
        }
      ]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          position: 'bottom'
        }
      },
      scales: {
        y: {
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
      Nu există erori sau avertismente în fișierele încărcate.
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
