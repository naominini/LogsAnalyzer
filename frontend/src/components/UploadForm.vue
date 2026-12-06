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
  <div class="upload-card">
    <h2>Încarcă un fișier de log</h2>

    <div class="upload-controls">
      <input type="file" accept=".log,.txt" @change="laSelectare" />

      <button :disabled="seIncarca" @click="trimite">
        {{ seIncarca ? 'Se încarcă...' : 'Încarcă' }}
      </button>
    </div>

    <p v-if="eroare" class="eroare">{{ eroare }}</p>
  </div>
</template>

<style scoped>
.upload-card {
  display: block;
  width: 100%;
  box-sizing: border-box;
  background-color: #ffffff;
  border: 1px solid #d5dce7;
  border-radius: 10px;
  padding: 12px 16px;
  margin: 0 0 12px 0;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}

.upload-card h2 {
  margin: 0 0 8px;
  font-size: 17px;
  font-weight: 600;
  color: #252b35;
}

.upload-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

input[type="file"] {
  padding: 5px;
  border: 1px solid #dce1e8;
  border-radius: 6px;
  background: white;
  color: #454b54;
  font-size: 12px;
}

input[type="file"]::file-selector-button {
  background: #eef2ff;
  color: #405fa8;
  border: 1px solid #dfe6fb;
  padding: 6px 10px;
  border-radius: 5px;
  margin-right: 8px;
  cursor: pointer;
  font-weight: 600;
}

button {
  background: #eef2ff;
  color: #405fa8;
  border: 1px solid #dfe6fb;
  padding: 7px 14px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

button:hover:not(:disabled) {
  background: #dfe7ff;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.eroare {
  color: #c0392b;
  font-size: 12px;
  margin: 6px 0 0;
}
</style>
