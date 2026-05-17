import api from './axios'
export const machinesApi = {
  getAll: () => api.get('/machines'),
  getById: (id) => api.get(`/machines/${id}`),
  updateStatus: (id, status) => api.patch(`/machines/${id}/status?status=${status}`)
}
