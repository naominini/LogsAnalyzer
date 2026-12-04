import axios from 'axios'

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

export function listaUtilizatori() {
    return api.get('/admin/users').then(r => r.data)
}

export function schimbaStatus(id) {
    return api.put(`/admin/users/${id}/status`).then(r => r.data)
}

export function schimbaRol(id, rol) {
    return api.put(`/admin/users/${id}/role`, rol, {
        headers: {
            'Content-Type': 'text/plain'
        }
    }).then(r => r.data)
}

export function stergeUtilizator(id) {
    return api.delete(`/admin/users/${id}`)
}

export function statisticiGenerale() {
    return api.get('/admin/statistics').then(r => r.data)
}