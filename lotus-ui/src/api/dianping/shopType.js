import request from '@/utils/request'

// 查询商户类型列表
export function listShopType(query) {
  return request({
    url: '/dianping/shopType/list',
    method: 'get',
    params: query
  })
}

// 查询商户类型详细
export function getShopType(id) {
  return request({
    url: '/dianping/shopType/' + id,
    method: 'get'
  })
}

// 新增商户类型
export function addShopType(data) {
  return request({
    url: '/dianping/shopType',
    method: 'post',
    data: data
  })
}

// 修改商户类型
export function updateShopType(data) {
  return request({
    url: '/dianping/shopType',
    method: 'put',
    data: data
  })
}

// 删除商户类型
export function delShopType(id) {
  return request({
    url: '/dianping/shopType/' + id,
    method: 'delete'
  })
}
