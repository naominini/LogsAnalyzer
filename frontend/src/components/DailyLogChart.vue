
<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import Chart from 'chart.js/auto'

const props = defineProps({
  statistici: {
    type: Array,
    default: () => []
  }
})

const canvas = ref(null)
let grafic = null

function creeazaGrafic() {
  if (grafic) {
    grafic.destroy()
  }

  grafic = new Chart(canvas.value, {
    type: 'line',
    data: {
      labels: props.statistici.map(stat => stat.data),
      datasets: [{
        label: 'Număr de intrări',
        data: props.statistici.map(stat => stat.total),
        borderColor: '#36A2EB',
        backgroundColor: 'rgba(54, 162, 235, 0.2)',
        fill: true,
        tension: 0.3
      }]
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
  creeazaGrafic()
})

watch(() => props.statistici, () => {
  creeazaGrafic()
}, { deep: true })

onBeforeUnmount(() => {
  if (grafic) {
    grafic.destroy()
  }
})
</script>

<template>
  <div class="chart-container">
    <canvas ref="canvas"></canvas>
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
