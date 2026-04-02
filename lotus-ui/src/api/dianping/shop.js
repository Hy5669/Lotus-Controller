import request from '@/utils/request'

// 查询商户管理列表
export function listShop(query) {
  return request({
    url: '/dianping/shop/list',
    method: 'get',
    params: query
  })
}

// 查询商户管理详细
export function getShop(shopId) {
  return request({
    url: '/dianping/shop/' + shopId,
    method: 'get'
  })
}

// 新增商户管理
export function addShop(data) {
  return request({
    url: '/dianping/shop',
    method: 'post',
    data: data
  })
}

// 修改商户管理
export function updateShop(data) {
  return request({
    url: '/dianping/shop',
    method: 'put',
    data: data
  })
}

// 删除商户管理
export function delShop(shopId) {
  return request({
    url: '/dianping/shop/' + shopId,
    method: 'delete'
  })
}
