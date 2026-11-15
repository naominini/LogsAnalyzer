<script setup>
import { ref, onMounted } from 'vue'
import { listaFisiere } from './api/logApi'
import UploadForm from './components/UploadForm.vue'
import FileList from './components/FileList.vue'

const fisiere = ref([])

async function incarcaLista() {
  fisiere.value = await listaFisiere()
}

onMounted(incarcaLista)
</script>

<template>
  <main style="max-width: 800px; margin: 0 auto; padding: 24px">
    <h1>Logs Analyzer</h1>
    <UploadForm @incarcat="incarcaLista" />
    <FileList :fisiere="fisiere" />
  </main>
</template>