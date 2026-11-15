<script setup>
import { ref } from 'vue'
import { incarcaFisier } from '../api/logApi'

const emit = defineEmits(['incarcat'])

const fisier = ref(null)
const seIncarca = ref(false)
const eroare = ref('')

function laSelectare(event) {
  fisier.value = event.target.files[0]
}

async function trimite() {
  if (!fisier.value) {
    eroare.value = 'Alegeți un fișier'
    return
  }
  eroare.value = ''
  seIncarca.value = true
  try {
    await incarcaFisier(fisier.value)
    emit('incarcat')
  } catch (e) {
    eroare.value = e.response?.data?.detail || 'Încărcarea a eșuat'
  } finally {
    seIncarca.value = false
  }
}
</script>

<template>
  <div class="card">
    <h2>Încarcă un fișier de log</h2>
    <input type="file" accept=".log,.txt" @change="laSelectare" />
    <button :disabled="seIncarca" @click="trimite">
      {{ seIncarca ? 'Se încarcă...' : 'Încarcă' }}
    </button>
    <p v-if="eroare" class="eroare">{{ eroare }}</p>
  </div>
</template>

<style scoped>
.card { background: white; padding: 16px; border-radius: 8px; margin-bottom: 16px; }
button { margin-left: 8px; padding: 6px 14px; cursor: pointer; }
.eroare { color: #c0392b; }
</style>