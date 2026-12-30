import axios from 'axios'
import { fetchEventSource } from '@microsoft/fetch-event-source'

const api = axios.create({
    baseURL: 'http://localhost:8080/api'
})

api.interceptors.request.use(config => {
    const token = localStorage.getItem('token')

    if (token) {
        config.headers.Authorization = `Bearer ${token}`
    }

    return config
})

export function listaFisiere() {
    return api.get('/logs').then(r => r.data)
}

export function incarcaFisier(fisier, progressId) {
    const formular = new FormData()
    formular.append('file', fisier)
    formular.append('progressId', progressId)

    return api.post('/logs/upload', formular).then(r => r.data)
}

export function ascultaProgres(progressId, onProgress) {
    const token = localStorage.getItem('token')
    const controller = new AbortController()

    let rezolvaConectarea
    let respingeConectarea

    const conectat = new Promise((resolve, reject) => {
        rezolvaConectarea = resolve
        respingeConectarea = reject
    })

    const terminat = fetchEventSource(
        `http://localhost:8080/api/logs/progress/${progressId}`,
        {
            headers: {
                Authorization: `Bearer ${token}`
            },
            signal: controller.signal,

            async onopen(response) {
                if (!response.ok) {
                    const eroare = new Error(
                        'Conexiunea pentru progres a eșuat.'
                    )
                    respingeConectarea(eroare)
                    throw eroare
                }

                rezolvaConectarea()
            },

            onmessage(event) {
                if (event.event === 'progress') {
                    const date = JSON.parse(event.data)

                    console.log('PROGRES PRIMIT:', date)

                    onProgress(date)

                    if (
                        date.status === 'COMPLETED' ||
                        date.status === 'ERROR'
                    ) {
                        controller.abort()
                    }
                }
            },

            onerror(error) {
                respingeConectarea(error)
                throw error
            }
        }
    )

    return { conectat, terminat }
}

export function statisticiUtilizator() {
    return api.get('/logs/statistics').then(r => r.data)
}

export function statisticiFisier(id) {
    return api.get(`/logs/${id}/stats`).then(r => r.data)
}

export function statisticiZilnice() {
    return api.get('/logs/statistics/daily').then(r => r.data)
}

export function statisticiEroriPeFisiere() {
    return api.get('/logs/statistics/errors-by-file').then(r => r.data)
}

export function statisticiZilnicePeNivel() {
    return api.get('/logs/statistics/daily-by-level').then(r => r.data)
}

export function intrariFisier(id, level = null, page = 0, size = 20) {
    return api.get(`/logs/${id}/entries`, {
        params: {
            level: level || undefined,
            page,
            size
        }
    }).then(r => r.data)
}

export function stergeFisier(id) {
    return api.delete(`/logs/${id}`)
}