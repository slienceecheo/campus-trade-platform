import request from './request'

export function getNotificationsAPI(page = 1, size = 10) {
  return request.get('/notification/list', { params: { page, size } })
}

export function markAsReadAPI(id) {
  return request.put(`/notification/${id}/read`)
}

export function markAllAsReadAPI() {
  return request.put('/notification/read-all')
}

export function getUnreadCountAPI() {
  return request.get('/notification/unread-count')
}
