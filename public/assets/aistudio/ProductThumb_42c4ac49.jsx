import { useEffect, useState } from 'react'
import { catBySlug } from '../shop'

/* Product picture if the owner uploaded one, otherwise the product emoji on the category tint. */
export default function ProductThumb({ product, className = '', emojiClassName = 'text-2xl' }) {
  const cat = catBySlug(product?.cat)
  const [failed, setFailed] = useState(false)
  const [loaded, setLoaded] = useState(false)

  const image = product?.image && !failed ? product.image : null

  useEffect(() => {
    setFailed(false)
    setLoaded(false)
  }, [product?.image])

  return (
    <div className={`relative overflow-hidden bg-gradient-to-br ${cat.tint} ${className}`}>
      {!image && (
        <div className="absolute inset-0 flex items-center justify-center">
          <span className={`${emojiClassName} leading-none drop-shadow-sm select-none`}>{product?.emoji || cat.emoji}</span>
        </div>
      )}
      {image && !loaded && <div className="absolute inset-0 animate-pulse bg-white/50" />}
      {image && (
        <img
          src={image}
          alt={product?.name || ''}
          loading="lazy"
          onLoad={() => setLoaded(true)}
          onError={() => setFailed(true)}
          className={`absolute inset-0 h-full w-full object-cover transition-opacity duration-300 ${loaded ? 'opacity-100' : 'opacity-0'}`}
        />
      )}
    </div>
  )
}
