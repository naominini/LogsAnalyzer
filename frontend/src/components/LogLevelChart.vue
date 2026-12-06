
<script setup>
import { ref, onMounted, onBeforeUnmount, watch, computed } from 'vue'
import Chart from 'chart.js/auto'

const props = defineProps({
  distributie: {
    type: Array,
    default: () => []
  }
})

const canvas = ref(null)
let grafic = null

const culori = [
  '#36A2EB',
  '#FF6384',
  '#FFCE56',
  '#4BC0C0',
  '#9966FF'
]

const total = computed(() =>
    props.distributie.reduce((suma, stat) => suma + stat.total, 0)
)

const procente = computed(() =>
    props.distributie.map((stat, index) => ({
      ...stat,
      procent: total.value > 0
          ? (stat.total / total.value * 100).toFixed(1)
          : 0,
      culoare: culori[index % culori.length]
    }))
)

function creeazaGrafic() {
  if (grafic) {
    grafic.destroy()
  }

  grafic = new Chart(canvas.value, {
    type: 'doughnut',
    data: {
      labels: props.distributie.map(stat => stat.level),
      datasets: [{
        data: props.distributie.map(stat => stat.total),
        backgroundColor: props.distributie.map((stat, index) =>
            culori[index % culori.length]
        ),
        borderWidth: 2
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          display: false
        }
      }
    }
  })
}

onMounted(creeazaGrafic)

watch(() => props.distributie, creeazaGrafic, { deep: true })

onBeforeUnmount(() => {
  if (grafic) {
    grafic.destroy()
  }
})
</script>

<template>
  <div class="chart-layout">
    <div class="chart-container">
      <canvas ref="canvas"></canvas>
    </div>

    <div class="chart-legend">
      <div
          v-for="stat in procente"
          :key="stat.level"
          class="legend-item"
      >
        <span
            class="legend-color"
            :style="{ backgroundColor: stat.culoare }"
        ></span>

        <span class="legend-level">{{ stat.level }}</span>
        <strong>{{ stat.procent }}%</strong>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chart-layout {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  flex-wrap: wrap;
}

.chart-container {
  position: relative;
  width: 100%;
  max-width: 350px;
  height: 300px;
}

.chart-legend {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 150px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  flex-shrink: 0;
}

.legend-level {
  flex: 1;
  color: #555;
}

.legend-item strong {
  color: #222;
}
</style>
