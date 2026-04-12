import request from './request'

export const statistic = (params) => {
  return request.get('/account/statistic', { params })
}
