import request from './request'

export function loginAPI(data) {
  return request.post('/auth/login', data)
}

export function registerAPI(data) {
  return request.post('/auth/register', data)
}

export function getUserInfo() {
  return request.get('/user/info')
}

export function updateUserInfo(data) {
  return request.put('/user/profile', data)
}

export function updatePassword(data) {
  return request.put('/user/password', data)
}

export function uploadAvatar(data) {
  return request.post('/user/avatar', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
