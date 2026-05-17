import api from './axios'
export const alertsApi = {
  getUnacknowledged: (page = 0, size = 20) => api.get(`/alerts?page=${page}&size=${size}`),
  getCount: () => api.get('/alerts/count'),
  acknowledge: (id) => api.patch(`/alerts/${id}/acknowledge`)
}
