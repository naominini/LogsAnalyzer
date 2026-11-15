import axios from 'axios'

const api = axios.create({
    baseURL: 'http://localhost:8080/api'
})

export function listaFisiere() {
    return api.get('/logs').then(r => r.data)
}

export function incarcaFisier(fisier) {
    const formular = new FormData()
    formular.append('file', fisier)
    return api.post('/logs/upload', formular).then(r => r.data)
}