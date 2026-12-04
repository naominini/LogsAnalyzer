
<script setup>
import { ref, onMounted } from 'vue'
import { listaFisiere, statisticiUtilizator } from './api/logApi'
import { autentifica, inregistreaza } from './api/authApi'
import UploadForm from './components/UploadForm.vue'
import FileList from './components/FileList.vue'
import AdminPanel from './components/AdminPanel.vue'

const fisiere = ref([])
const statistici = ref(null)
const token = ref(localStorage.getItem('token'))
const email = ref(localStorage.getItem('email') || '')
const rol = ref(localStorage.getItem('role') || '')

const emailForm = ref('')
const parolaForm = ref('')
const esteInregistrare = ref(false)
const eroare = ref('')
const mesaj = ref('')
const seIncarca = ref(false)
const paginaCurenta = ref('acasa')

async function incarcaLista() {
  fisiere.value = await listaFisiere()

  if (rol.value === 'USER') {
    await incarcaStatistici()
  }
}

async function incarcaStatistici() {
  try {
    statistici.value = await statisticiUtilizator()
  } catch (error) {
    console.error('Nu s-au putut încărca statisticile:', error)
  }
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
  <main style="max-width: 1000px; margin: 0 auto; padding: 24px">
    <header class="header">
      <div class="header-left">
        <h1>Logs Analyzer</h1>

        <nav class="navigation">
          <button @click="paginaCurenta = 'acasa'">Acasă</button>
          <button @click="paginaCurenta = 'fisiere'">Toate fișierele</button>
        </nav>
      </div>

      <div v-if="token" class="user-info">
    <span>
      Autentificat ca: <strong>{{ email }}</strong> ({{ rol }})
    </span>
        <button @click="delogheaza">Logout</button>
      </div>
    </header>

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
      <UploadForm v-if="paginaCurenta === 'fisiere'" @incarcat="incarcaLista" />
      <section v-if="paginaCurenta === 'acasa' && rol === 'USER' && statistici" style="margin: 24px 0">
        <h2>Dashboard</h2>

        <div style="display: flex; gap: 20px; margin-bottom: 24px">
          <div style="border: 1px solid #ccc; padding: 16px; flex: 1">
            <h3>Fișiere încărcate</h3>
            <p style="font-size: 24px">{{ statistici.fisiere }}</p>
          </div>

          <div style="border: 1px solid #ccc; padding: 16px; flex: 1">
            <h3>Total intrări</h3>
            <p style="font-size: 24px">{{ statistici.intrari }}</p>
          </div>
        </div>

        <h3>Distribuția nivelurilor de log</h3>

        <p v-if="statistici.distributie.length === 0">
          Nu există încă intrări în fișierele încărcate.
        </p>

        <div v-for="stat in statistici.distributie" :key="stat.level"
             style="margin-bottom: 8px">
          <strong>{{ stat.level }}:</strong> {{ stat.total }}
        </div>
      </section>
      <FileList
          v-if="paginaCurenta === 'acasa'"
          :fisiere="fisiere"
          :limita="5"
          titlu="Ultimele 5 fișiere"
      />

      <FileList
          v-else
          :fisiere="fisiere"
          titlu="Toate fișierele"
      />
      <AdminPanel v-if="rol === 'ADMIN'" />
    </div>
  </main>
</template>
