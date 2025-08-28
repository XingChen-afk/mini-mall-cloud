import request from './request'

export function login(data) {
  return request.post('/user/auth/login', data)
}

export function register(data) {
  return request.post('/user/auth/register', data)
}

export function getCurrentUser() {
  return request.get('/user/users/me')
}
