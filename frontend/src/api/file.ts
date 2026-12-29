import request from './request'

export function uploadFile(file: File) {
  const form = new FormData()
  form.append('file', file)
  return request.post<unknown, { url: string }>('/file/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
