
<script setup>
import { ref, onMounted } from 'vue'
import { listaFisiere } from './api/logApi'
import { autentifica, inregistreaza } from './api/authApi'
import UploadForm from './components/UploadForm.vue'
import FileList from './components/FileList.vue'
import AdminPanel from './components/AdminPanel.vue'

const fisiere = ref([])
const token = ref(localStorage.getItem('token'))
const email = ref(localStorage.getItem('email') || '')
const rol = ref(localStorage.getItem('role') || '')

const emailForm = ref('')
const parolaForm = ref('')
const esteInregistrare = ref(false)
const eroare = ref('')
const mesaj = ref('')
const seIncarca = ref(false)

async function incarcaLista() {
  fisiere.value = await listaFisiere()
}

async function login() {
  eroare.value = ''
  mesaj.value = ''
  seIncarca.value = true

  try {
    const raspuns = await autentifica(
        emailForm.value,
        parolaForm.value
    )

    localStorage.setItem('token', raspuns.token)
    localStorage.setItem('email', raspuns.email)
    localStorage.setItem('role', raspuns.role)

    token.value = raspuns.token
    email.value = raspuns.email
    rol.value = raspuns.role

    parolaForm.value = ''

    await incarcaLista()
  } catch (error) {
    eroare.value = error.response?.data?.detail ||
        'Email sau parolă incorectă.'
  } finally {
    seIncarca.value = false
  }
}

async function register() {
  eroare.value = ''
  mesaj.value = ''
  seIncarca.value = true

  try {
    await inregistreaza(emailForm.value, parolaForm.value)

    mesaj.value = 'Cont creat cu succes! Acum te poți autentifica.'
    esteInregistrare.value = false
    parolaForm.value = ''
  } catch (error) {
    eroare.value = error.response?.data?.detail ||
        error.response?.data?.message ||
        'Nu s-a putut crea contul.'
  } finally {
    seIncarca.value = false
  }
}

function delogheaza() {
  localStorage.removeItem('token')
  localStorage.removeItem('email')
  localStorage.removeItem('role')

  token.value = null
  email.value = ''
  rol.value = ''
  fisiere.value = []
}

onMounted(async () => {
  if (token.value) {
    try {
      await incarcaLista()
    } catch (error) {
      if (error.response?.status === 401) {
        delogheaza()
      }
    }
  }
})
</script>

<template>
  <main style="max-width: 800px; margin: 0 auto; padding: 24px">
    <h1>Logs Analyzer</h1>

    <div v-if="!token">
      <h2>{{ esteInregistrare ? 'Register' : 'Login' }}</h2>

      <form @submit.prevent="esteInregistrare ? register() : login()">
        <div style="margin-bottom: 12px">
          <label>Email</label>
          <input
              v-model="emailForm"
              type="email"
              required
              style="display: block; padding: 8px; width: 100%"
          />
        </div>

        <div style="margin-bottom: 12px">
          <label>Parolă</label>
          <input
              v-model="parolaForm"
              type="password"
              required
              style="display: block; padding: 8px; width: 100%"
          />
        </div>

        <button type="submit" :disabled="seIncarca">
          {{ seIncarca ? 'Se procesează...' : (esteInregistrare ? 'Creează cont' : 'Autentificare') }}
        </button>
      </form>

      <p v-if="eroare" style="color: red">{{ eroare }}</p>
      <p v-if="mesaj" style="color: green">{{ mesaj }}</p>

      <p>
        {{ esteInregistrare ? 'Ai deja cont?' : 'Nu ai cont?' }}

        <button @click="esteInregistrare = !esteInregistrare; eroare = ''; mesaj = ''">
          {{ esteInregistrare ? 'Login' : 'Register' }}
        </button>
      </p>
    </div>

    <div v-else>
      <p>
        Autentificat ca: <strong>{{ email }}</strong>
        ({{ rol }})
      </p>

      <button @click="delogheaza">Logout</button>

      <UploadForm @incarcat="incarcaLista" />
      <FileList :fisiere="fisiere" />
      <AdminPanel v-if="rol === 'ADMIN'" />
    </div>
  </main>
</template>
