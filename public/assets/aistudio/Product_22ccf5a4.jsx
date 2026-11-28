import { useEffect, useMemo, useState } from 'react'
import { Link, useParams, useNavigate } from 'react-router-dom'
import { ArrowRight, Heart, Minus, Plus, ShoppingCart, Check, Package } from 'lucide-react'
import Header from '../components/Header'
import ProductCard from '../components/ProductCard'
import ProductThumb from '../components/ProductThumb'
import { db } from '../lib/db'
import { useLiveShared } from '../lib/useLive'
import { catBySlug, money, productUnits, limitFor } from '../shop'
import { useCart } from '../hooks/useCart'

export default function Product({ search, onSearchChange }) {
  const { sku } = useParams()
  const navigate = useNavigate()
  const [product, setProduct] = useState(null)
  const [loading, setLoading] = useState(true)
  const [unitLabel, setUnitLabel] = useState(null)
  const [qty, setQty] = useState(1)
  const [added, setAdded] = useState(false)
  const { add, toggleFav, isFav } = useCart()

  useEffect(() => {
    let alive = true
    setLoading(true)
    db.selectShared('products', { sku }, { limit: 1 })
      .then((rows) => {
        if (!alive) return
        const p = rows?.[0] || null
        setProduct(p)
        setUnitLabel(p ? productUnits(p)[0].label : null)
        setLoading(false)
      })
      .catch(() => alive && setLoading(false))
    return () => {
      alive = false
    }
  }, [sku])

  const { data: relatedData } = useLiveShared('products', { filters: { cat: product?.cat || '___' }, limit: 6 })
  const related = useMemo(
    () => (Array.isArray(relatedData) ? relatedData.filter((r) => r.sku !== sku).slice(0, 4) : []),
    [relatedData, sku],
  )

  if (loading) {
    return (
      <>
        <Header search={search} onSearchChange={onSearchChange} />
        <div className="mx-auto w-full max-w-3xl px-3 pt-3 pb-28">
          <div className="h-64 animate-pulse rounded-3xl bg-stone-100" />
          <div className="mt-4 h-6 w-2/3 animate-pulse rounded bg-stone-100" />
          <div className="mt-2 h-4 w-1/3 animate-pulse rounded bg-stone-100" />
        </div>
      </>
    )
  }

  if (!product) {
    return (
      <>
        <Header search={search} onSearchChange={onSearchChange} />
        <div className="mx-auto w-full max-w-3xl px-3 py-20 text-center pb-28">
          <p className="font-display font-extrabold text-lg text-stone-800">المنتج غير متاح</p>
          <p className="text-[12.5px] text-stone-500 mt-1">يمكن اتحذف من الكتالوج</p>
          <button onClick={() => navigate('/categories')} className="mt-4 rounded-full bg-primary px-5 py-2.5 text-[13px] font-bold text-white">
            رجوع للأقسام
          </button>
        </div>
      </>
    )
  }

  const cat = catBySlug(product.cat)
  const units = productUnits(product)
  const unit = units.find((u) => u.label === unitLabel) || units[0]
  const fav = isFav(product.sku)
  const oldUnit = product.oldPrice && product.offer ? product.oldPrice : null
  const limit = limitFor(product, unit.label)
  const soldOut = limit !== null && limit <= 0
  const safeQty = limit === null ? qty : Math.min(qty, limit)

  const addToCart = () => {
    if (soldOut) return
    add(product, unit.label, safeQty)
    setAdded(true)
    setTimeout(() => setAdded(false), 1600)
  }

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-5xl px-3 md:px-8 pt-3 md:pt-6 pb-40 md:pb-12">
        <div className="flex items-center gap-2 mb-3">
          <Link to={`/category/${product.cat}`} className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-600 active:scale-90 transition">
            <ArrowRight size={18} />
          </Link>
          <span className="text-[11.5px] text-stone-500">{cat.name}</span>
        </div>

        <div className="grid md:grid-cols-2 gap-4 md:gap-8">
          <div className="relative">
            <ProductThumb
              product={product}
              className="aspect-[4/3] w-full md:aspect-square rounded-3xl"
              emojiClassName="text-[100px] md:text-[150px]"
            />
            {product.offer && (
              <span className="absolute top-3 right-3 rounded-full bg-red-600 px-3 py-1 text-[11px] font-bold text-white shadow">عرض خاص</span>
            )}
          </div>

          <div>
            <h1 className="font-display text-xl md:text-3xl font-black text-stone-900 leading-snug">{product.name}</h1>
            <div className="mt-2 flex items-baseline gap-2">
              <span className="font-display text-2xl md:text-3xl font-black text-primary">{money(unit.price)}</span>
              {oldUnit && <span className="text-sm text-stone-400 line-through">{money(oldUnit)}</span>}
              <span className="text-[11.5px] text-stone-500">/ {unit.label}</span>
            </div>
            {product.desc && <p className="mt-3 text-[13px] leading-relaxed text-stone-600">{product.desc}</p>}

            <div className="mt-5 rounded-3xl border border-primary/25 bg-primary/5 p-3 md:p-4">
              <div className="flex items-center justify-between gap-2">
                <div>
                  <div className="font-display text-[14px] md:text-[15px] font-black text-stone-900">
                    {units.length > 1 ? 'هتشتريه إزاي؟' : 'وحدة البيع'}
                  </div>
                  <div className="text-[11px] text-stone-600 mt-0.5">
                    {units.length > 1 ? 'اختار الوحدة: كرتونة ولا علبة؟' : units[0].label}
                  </div>
                </div>
                <span className="shrink-0 rounded-full bg-white px-2.5 py-1 text-[10.5px] font-bold text-primary border border-primary/20">
                  {units.length} {units.length > 1 ? 'وحدات' : 'وحدة'}
                </span>
              </div>

              <div className={`mt-3 grid gap-2 ${units.length > 1 ? 'grid-cols-2' : 'grid-cols-1'}`}>
                {units.map((u) => {
                  const active = u.label === unit.label
                  return (
                    <button
                      key={u.label}
                      onClick={() => {
                        setUnitLabel(u.label)
                        const l = limitFor(product, u.label)
                        setQty((q) => (l === null ? q : Math.max(1, Math.min(q, l))))
                      }}
                      className={`relative flex items-center justify-between gap-2 rounded-2xl border-2 px-3 py-2.5 text-right transition active:scale-[0.97] ${
                        active
                          ? 'border-primary bg-white shadow-sm shadow-primary/15'
                          : 'border-transparent bg-white/70 hover:bg-white'
                      }`}
                    >
                      <div className="min-w-0">
                        <div className={`text-[13.5px] font-black truncate ${active ? 'text-primary' : 'text-stone-700'}`}>
                          {u.label}
                        </div>
                        <div className="text-[11.5px] font-bold text-stone-500">{money(u.price)}</div>
                      </div>
                      <span
                        className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border-2 transition ${
                          active ? 'border-primary bg-primary text-white' : 'border-stone-300 bg-white'
                        }`}
                      >
                        {active && <Check size={12} strokeWidth={3.5} />}
                      </span>
                    </button>
                  )
                })}
              </div>
            </div>

            <div className="mt-5 flex items-center gap-3">
              <div className="flex items-center rounded-full border border-stone-200 bg-white">
                <button
                  onClick={() => setQty((q) => Math.max(1, q - 1))}
                  disabled={safeQty <= 1}
                  className="h-11 w-11 flex items-center justify-center text-stone-600 active:scale-90 transition disabled:opacity-30"
                  aria-label="أقل"
                >
                  <Minus size={17} />
                </button>
                <span className="w-10 text-center font-display font-extrabold text-[15px]">{safeQty}</span>
                <button
                  onClick={() => setQty((q) => (limit === null ? q + 1 : Math.min(q + 1, Math.max(1, limit))))}
                  disabled={soldOut || (limit !== null && safeQty >= limit)}
                  className="h-11 w-11 flex items-center justify-center text-stone-600 active:scale-90 transition disabled:opacity-30"
                  aria-label="أكثر"
                >
                  <Plus size={17} />
                </button>
              </div>
              <button
                onClick={() => toggleFav(product.sku)}
                className={`flex h-11 w-11 items-center justify-center rounded-full border transition active:scale-90 ${
                  fav ? 'border-red-200 bg-red-50 text-red-600' : 'border-stone-200 bg-white text-stone-500'
                }`}
                aria-label="المفضلة"
              >
                <Heart size={18} fill={fav ? 'currentColor' : 'none'} />
              </button>
              <div className="ms-auto text-right">
                <div className="text-[11px] text-stone-500">الإجمالي</div>
                <div className="font-display font-black text-lg text-secondary">{money(unit.price * safeQty)}</div>
              </div>
            </div>

            {soldOut && (
              <div className="mt-3 flex items-start gap-1.5 rounded-xl bg-red-50 px-2.5 py-2 text-[11.5px] font-bold text-red-700">
                <Package size={14} className="mt-0.5 shrink-0" />
                <span>غير متاح حاليًا — كلمنا لو محتاجه بالجملة</span>
              </div>
            )}

            <button
              onClick={addToCart}
              disabled={soldOut}
              className={`mt-5 hidden md:flex w-full items-center justify-center gap-2 rounded-full py-3.5 text-[14px] font-bold text-white transition active:scale-[0.99] disabled:opacity-50 ${
                added ? 'bg-emerald-600' : 'bg-primary hover:bg-primary/90 shadow-lg shadow-primary/25'
              }`}
            >
              {added ? <Check size={18} /> : <ShoppingCart size={18} />}
              {added ? 'تمت الإضافة للسلة' : soldOut ? 'خلص من المخزون' : `أضف ${safeQty} ${unit.label} للسلة`}
            </button>
          </div>
        </div>

        {related.length > 0 && (
          <section className="mt-8">
            <h2 className="font-display text-lg md:text-xl font-extrabold text-stone-900 mb-2.5">من نفس القسم</h2>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-2.5 md:gap-4">
              {related.map((p, i) => (
                <ProductCard key={p.id || p.sku} product={p} index={i} />
              ))}
            </div>
          </section>
        )}
      </div>

      {/* sticky add bar (mobile) */}
      <div className="md:hidden fixed inset-x-0 z-30 px-3" style={{ bottom: 'calc(4.5rem + env(safe-area-inset-bottom, 0px))' }}>
        <button
          onClick={addToCart}
          disabled={soldOut}
          className={`flex w-full items-center justify-center gap-2 rounded-full py-3.5 text-[14px] font-bold text-white shadow-xl transition active:scale-[0.99] disabled:bg-stone-400 ${
            added ? 'bg-emerald-600' : 'bg-primary'
          }`}
        >
          {added ? <Check size={18} /> : <ShoppingCart size={18} />}
          {added ? 'تمت الإضافة للسلة' : soldOut ? 'خلص من المخزون' : `أضف ${safeQty} ${unit.label} · ${money(unit.price * safeQty)}`}
        </button>
      </div>
    </>
  )
}
