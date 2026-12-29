const key = 'digi.v04.login'
export const loggedIn = () => !!sessionStorage.getItem(key)
export const forget = () => sessionStorage.removeItem(key)
export const remember = token => sessionStorage.setItem(key, token)

export async function request(path, data, authenticated = false) {
  const headers = {}
  if (authenticated && loggedIn()) headers.Authorization = 'Bearer ' + sessionStorage.getItem(key)
  const multipart = data instanceof FormData
  if (data && !multipart) headers['Content-Type'] = 'application/json'
  const response = await fetch('/api/' + path, {
    method: data ? 'POST' : 'GET', headers, body: multipart ? data : data ? JSON.stringify(data) : undefined
  })
  if (!response.ok) throw Object.assign(new Error('请求未完成'), {status: response.status})
  if (response.status === 204 || response.status === 201 && path === 'posts') return
  return response.json()
}
