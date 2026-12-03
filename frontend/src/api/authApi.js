
import axios from 'axios'

const api = axios.create({
    baseURL: 'http://localhost:8080/api'
})

export function inregistreaza(email, password) {
    return api.post('/auth/register', {
        email,
        password
    }).then(r => r.data)
}

export function autentifica(email, password) {
    return api.post('/auth/login', {
        email,
        password
    }).then(r => r.data)
}
