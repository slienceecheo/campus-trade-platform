import request from './request'

export function submitEvaluationAPI(data) {
  return request.post('/evaluation/submit', data)
}

export function getMyEvaluationsAPI() {
  return request.get('/evaluation/my')
}

export function getOrderEvaluationAPI(orderId) {
  return request.get(`/evaluation/order/${orderId}`)
}
