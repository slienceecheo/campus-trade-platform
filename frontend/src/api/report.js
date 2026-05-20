import request from './request'

export function submitReportAPI(data) {
  return request.post('/report/submit', data)
}

export function getReportsAPI(params = {}) {
  return request.get('/report/list', { params })
}

export function getReportDetailAPI(id) {
  return request.get(`/report/${id}`)
}

export function handleReportAPI(id, data) {
  return request.put(`/report/${id}/handle`, data)
}
