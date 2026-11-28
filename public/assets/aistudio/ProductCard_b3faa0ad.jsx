import { Link } from 'react-router-dom'
import { Plus, Minus, Heart, Package } from 'lucide-react'
import { catBySlug, money, basePrice, productUnits, limitFor } from '../shop'
import { useCart } from '../hooks/useCart'
import ProductThumb from './ProductThumb'

export default function ProductCard({ product, index = 0 }) {
  const { add, setQty, items, toggleFav, isFav } = useCart()
  const cat = catBySlug(product.cat)
  const price = basePrice(product)
  const units = productUnits(product)
  const fav = isFav(product.sku)
  const hasOffer = product.offer && product.oldPrice
  const limit = limitFor(product, units[0].label)
  const soldOut = limit !== null && limit <= 0

  /* كمية الصنف في السلة على الوحدة الأساسية (نفس وحدة زر الإضافة السريع) */
  const line = items.find((l) => l.sku === product.sku && l.unitLabel === units[0].label)
  const qty = line ? line.qty : 0
  const atMax = limit !== null && qty >= limit

  return (
    <div
      className="rise group relative flex flex-col rounded-2xl bg-white border border-stone-200/80 card-shadow overflow-hidden hover:border-primary/40 hover:shadow-lg transition"
      style={{ animationDelay: `${Math.min(index, 8) * 45}ms` }}
    >
      <Link to={`/product/${product.sku}`} className="flex flex-col flex-1 min-w-0">
        <div className="relative">
          <ProductThumb
            product={product}
            className={`aspect-[4/3] w-full ${soldOut ? 'opacity-55 grayscale' : ''}`}
            emojiClassName="text-[42px] md:text-[52px]"
          />
          {hasOffer && (
            <span className="absolute top-2 right-2 rounded-full bg-red-600 px-2 py-0.5 text-[10px] font-bold text-white shadow">
              خصم
            </span>
          )}
          {product.best && !hasOffer && (
            <span className="absolute top-2 right-2 rounded-full bg-primary px-2 py-0.5 text-[10px] font-bold text-white shadow">
              الأكثر مبيعاً
            </span>
          )}
          {soldOut && (
            <span className="absolute bottom-2 left-2 rounded-full bg-stone-900/85 px-2 py-0.5 text-[10px] font-bold text-white shadow">
              غير متاح حاليًا
            </span>
          )}
        </div>
        <div className="flex-1 px-2.5 pt-2 pb-1">
          <h3 className="text-[12.5px] md:text-sm font-bold text-stone-800 leading-snug line-clamp-2 min-h-[34px]">{product.name}</h3>
          <div className="mt-1 flex items-baseline gap-1.5 flex-wrap">
            <span className="font-display font-extrabold text-[15px] text-primary">{money(price)}</span>
            {hasOffer && <span className="text-[11px] text-stone-400 line-through">{money(product.oldPrice)}</span>}
          </div>
          <div className="text-[10.5px] text-stone-500 mt-0.5">{units.length > 1 ? `من ${units[0].label} إلى ${units[units.length - 1].label}` : units[0].label}</div>
        </div>
      </Link>

      <div className="flex items-center justify-between gap-1 px-2 pb-2">
        <button
          onClick={() => toggleFav(product.sku)}
          aria-label="أضف للمفضلة"
          className={`flex h-9 w-9 items-center justify-center rounded-full transition active:scale-90 ${
            fav ? 'bg-red-50 text-red-600' : 'text-stone-400 hover:bg-stone-100'
          }`}
        >
          <Heart size={17} fill={fav ? 'currentColor' : 'none'} />
        </button>

        {soldOut ? (
          <span className="flex h-9 items-center gap-1 rounded-full bg-stone-100 px-3 text-[11.5px] font-bold text-stone-500">
            <Package size={15} /> غير متاح
          </span>
        ) : qty > 0 ? (
          /* بعد الإضافة: عدّاد بالكمية المطلوبة */
          <div className="flex h-9 items-center gap-0.5 rounded-full bg-stone-100 p-0.5">
            <button
              onClick={() => setQty(line.key, qty - 1, limit)}
              aria-label="قلل الكمية"
              className="flex h-8 w-8 items-center justify-center rounded-full bg-white text-stone-700 shadow-sm active:scale-90 transition"
            >
              <Minus size={15} strokeWidth={3} />
            </button>
            <span className="min-w-[22px] text-center text-[13px] font-extrabold text-stone-800 tabular-nums">{qty}</span>
            <button
              onClick={() => add(product, units[0].label, 1)}
              disabled={atMax}
              aria-label="زيد الكمية"
              className="flex h-8 w-8 items-center justify-center rounded-full bg-secondary text-white shadow-sm active:scale-90 transition disabled:opacity-40"
            >
              <Plus size={15} strokeWidth={3} />
            </button>
          </div>
        ) : (
          <button
            onClick={() => add(product, units[0].label, 1)}
            aria-label="أضف للسلة"
            className="flex h-9 items-center gap-1 rounded-full bg-secondary px-3 text-white text-[12px] font-bold active:scale-95 transition-transform hover:bg-secondary/90"
          >
            <Plus size={16} strokeWidth={3} />
            أضف
          </button>
        )}
      </div>
    </div>
  )
}
