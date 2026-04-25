/**
 * 格式化日期时间为 yyyy-MM-dd HH:mm:ss
 */
export const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').substring(0, 19)
}
