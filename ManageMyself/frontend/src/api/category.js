import request from './request'

export const categoryList = (categoryType) => {
  return request.get('/account/category/list', { params: { categoryType } })
}

export const categoryAdd = (data) => {
  return request.post('/account/category/add', data)
}

export const categoryEdit = (data) => {
  return request.put('/account/category/edit', data)
}

export const categoryDelete = (id) => {
  return request.delete(`/account/category/delete/${id}`)
}
