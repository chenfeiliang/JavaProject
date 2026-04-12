import request from './request'

export const recordList = (params) => {
  return request.get('/account/record/list', { params })
}

export const recordAdd = (data) => {
  return request.post('/account/record/add', data)
}

export const recordEdit = (data) => {
  return request.put('/account/record/edit', data)
}

export const recordDelete = (id) => {
  return request.delete(`/account/record/delete/${id}`)
}
