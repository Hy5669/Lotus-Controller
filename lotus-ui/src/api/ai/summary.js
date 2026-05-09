import request from '@/utils/request'

/**
 * 获取AI数据摘要
 * 
 * @param {string} dataType 数据类型(user/order/shop)
 * @param {string} timeRange 时间范围(7d/30d/90d)
 * @returns {Promise}
 */
export function getAiSummary(dataType, timeRange) {
  return request({
    url: `/ai/summary/${dataType}`,
    method: 'get',
    params: {
      timeRange: timeRange || '7d'
    }
  })
}
