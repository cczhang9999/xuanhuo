export function getHost() {
  const { hostname } = window.location
  const parts = hostname.split('.')
  const tenant = parts[1]
  return tenant
}