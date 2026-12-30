
<script setup>
import { ref, onMounted } from 'vue'
import { autentifica, inregistreaza } from './api/authApi'
import { listaFisiere, statisticiUtilizator, statisticiZilnice } from './api/logApi'
import UploadForm from './components/UploadForm.vue'
import FileList from './components/FileList.vue'
import AdminPanel from './components/AdminPanel.vue'
import LogLevelChart from './components/LogLevelChart.vue'
import DailyLogChart from './components/DailyLogChart.vue'
import FileErrorsChart from './components/FileErrorsChart.vue'
import DailyLevelChart from './components/DailyLevelChart.vue'

const fisiere = ref([])
const statistici = ref(null)
const statisticiZilniceDate = ref([])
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
    await incarcaStatisticiZilnice()
  }
}

function actualizeazaDupaStergere(id) {
  fisiere.value = fisiere.value.filter(f => f.id !== id)
}

async function incarcaStatistici() {
  try {
    statistici.value = await statisticiUtilizator()
  } catch (error) {
    console.error('Nu s-au putut încărca statisticile:', error)
  }
}

async function incarcaStatisticiZilnice() {
  try {
    statisticiZilniceDate.value = await statisticiZilnice()
  } catch (error) {
    console.error('Nu s-au putut încărca statisticile zilnice:', error)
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
  <main class="app-container">
    <header class="header">
      <div class="header-left">
        <h1>Logs Analyzer</h1>

        <nav v-if="token" class="navigation">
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

    <div v-if="!token" class="auth-container">
      <div class="auth-card">
        <h2>{{ esteInregistrare ? 'Creează un cont' : 'Bine ai venit!' }}</h2>

        <p class="auth-subtitle">
          {{ esteInregistrare ? 'Înregistrează-te pentru a utiliza Logs Analyzer.' : 'Autentifică-te pentru a continua.' }}
        </p>

        <form @submit.prevent="esteInregistrare ? register() : login()">
          <div class="form-group">
            <label>Email</label>
            <input
                v-model="emailForm"
                type="email"
                placeholder="Introdu adresa de email"
                required
            />
          </div>

          <div class="form-group">
            <label>Parolă</label>
            <input
                v-model="parolaForm"
                type="password"
                placeholder="Introdu parola"
                required
            />
          </div>

          <button class="auth-submit" type="submit" :disabled="seIncarca">
            {{ seIncarca ? 'Se procesează...' : (esteInregistrare ? 'Creează cont' : 'Autentificare') }}
          </button>
        </form>

        <p v-if="eroare" class="auth-error">{{ eroare }}</p>
        <p v-if="mesaj" class="auth-success">{{ mesaj }}</p>

        <div class="auth-switch">
          {{ esteInregistrare ? 'Ai deja cont?' : 'Nu ai cont?' }}
          <button
              type="button"
              @click="esteInregistrare = !esteInregistrare; eroare = ''; mesaj = ''"
          >
            {{ esteInregistrare ? 'Autentifică-te' : 'Înregistrează-te' }}
          </button>
        </div>
      </div>
    </div>

    <div v-else class="authenticated-content" :class="{ 'files-layout': paginaCurenta === 'fisiere' }">
      <UploadForm v-if="paginaCurenta === 'fisiere'" @incarcat="incarcaLista" />
      <section
          v-if="paginaCurenta === 'acasa' && rol === 'USER' && statistici"
          class="dashboard"
      >
        <h2>Dashboard</h2>

        <div class="stats-cards">
          <div class="stat-card">
            <h3>Fișiere încărcate</h3>
            <p>{{ statistici.fisiere }}</p>
          </div>

          <div class="stat-card">
            <h3>Total intrări</h3>
            <p>{{ statistici.intrari }}</p>
          </div>
        </div>

        <div class="charts-container">
          <div class="chart-card">
            <h3>Distribuția nivelurilor de log</h3>
            <p v-if="statistici.distributie.length === 0">
              Nu există încă intrări în fișierele încărcate.
            </p>
            <LogLevelChart
                v-else
                :distributie="statistici.distributie"
            />
          </div>

          <div class="chart-card">
            <h3>Evoluția intrărilor în timp</h3>
            <p v-if="statisticiZilniceDate.length === 0">
              Nu există suficiente date pentru afișarea graficului.
            </p>
            <DailyLogChart
                v-else
                :statistici="statisticiZilniceDate"
            />
          </div>
          <div class="chart-card">
            <h3>Top fișiere cu cele mai multe erori</h3>
            <FileErrorsChart />
          </div>
          <div class="chart-card">
            <h3>Evoluția erorilor și avertismentelor în timp</h3>
            <DailyLevelChart />
          </div>
        </div>
        <br> </br>
      </section>
      <FileList
          v-if="paginaCurenta === 'acasa'"
          :fisiere="fisiere"
          :limita="5"
          titlu="Ultimele 5 fișiere"
          @sters="actualizeazaDupaStergere"
      />

      <FileList
          v-else
          :fisiere="fisiere"
          titlu="Toate fișierele"
          @sters="actualizeazaDupaStergere"
      />
      <AdminPanel v-if="rol === 'ADMIN' && paginaCurenta === 'acasa'" />
    </div>
  </main>
</template>