import { useState } from 'react'
import CategoryIcon from './CategoryIcon'

/* صورة القسم الحقيقية — ولو الصورة مش موجودة أو فشلت يرجع لأيقونة القسم */
export default function CategoryImage({ category, size, className = '', imgClassName = '', iconSize = 22 }) {
  const [failed, setFailed] = useState(false)
  const [loaded, setLoaded] = useState(false)
  const dim = size ? { width: size, height: size } : undefined

  if (!category?.image || failed) {
    return (
      <span style={dim} className={`flex items-center justify-center bg-stone-100 ${className}`}>
        <CategoryIcon slug={category?.slug} size={iconSize} strokeWidth={1.9} className={category?.accent} />
      </span>
    )
  }

  return (
    <span style={dim} className={`relative overflow-hidden bg-stone-100 ${className}`}>
      {!loaded && <span className="absolute inset-0 animate-pulse bg-stone-200" />}
      <img
        src={category.image}
        alt={category.name || ''}
        loading="lazy"
        onLoad={() => setLoaded(true)}
        onError={() => setFailed(true)}
        className={`h-full w-full object-cover transition-opacity duration-300 ${loaded ? 'opacity-100' : 'opacity-0'} ${imgClassName}`}
      />
    </span>
  )
}
