/* Shrinks a picked photo before upload so dozens of product pictures stay light. */
export function shrinkImage(file, maxSide = 1200, quality = 0.82) {
  return new Promise((resolve) => {
    if (!file || !file.type || !file.type.startsWith('image/') || file.type === 'image/gif') return resolve(file)
    let url
    try {
      url = URL.createObjectURL(file)
    } catch {
      return resolve(file)
    }
    const img = new Image()
    img.onload = () => {
      try {
        const w = img.naturalWidth || img.width
        const h = img.naturalHeight || img.height
        const scale = Math.min(1, maxSide / Math.max(w, h))
        if (scale >= 1 && file.size <= 400 * 1024) {
          URL.revokeObjectURL(url)
          return resolve(file)
        }
        const canvas = document.createElement('canvas')
        canvas.width = Math.max(1, Math.round(w * scale))
        canvas.height = Math.max(1, Math.round(h * scale))
        const ctx = canvas.getContext('2d')
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height)
        canvas.toBlob(
          (blob) => {
            URL.revokeObjectURL(url)
            resolve(blob || file)
          },
          'image/jpeg',
          quality,
        )
      } catch {
        URL.revokeObjectURL(url)
        resolve(file)
      }
    }
    img.onerror = () => {
      URL.revokeObjectURL(url)
      resolve(file)
    }
    img.src = url
  })
}
