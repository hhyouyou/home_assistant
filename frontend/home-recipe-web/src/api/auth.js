import request from '@/utils/request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function guestLoginApi(guestCode) {
  return request.post('/auth/guest-login', { guestCode })
}

export function logout() {
  return request.post('/auth/logout')
}

export function getCurrentUser() {
  return request.get('/auth/me')
}
