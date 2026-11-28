import { useEffect, useState } from 'react'
import { useSearchParams, useNavigate, Link } from 'react-router-dom'
import { Search as SearchIcon } from 'lucide-react'
import Header from '../components/Header'
import ProductCard from '../components/ProductCard'
import { db } from '../lib/db'

const SUGGESTIONS = ['زيت', 'أرز', 'سكر', 'مكرونة', 'شاي', 'مناديل', 'جبنة', 'مياه']

export default function Search({ search, onSearchChange }) {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const q = (params.get('q') || '').trim()
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(false)

  // live search while typing in the header on this screen
  useEffect(() => {
    const next = (search || '').trim()
    if (!next || next === q) return
    const t = setTimeout(() => navigate(`/search?q=${encodeURIComponent(next)}`, { replace: true }), 350)
    return () => clearTimeout(t)
  }, [search, q, navigate])

  useEffect(() => {
    let alive = true
    if (!q) {
      setResults([])
      return
    }
    setLoading(true)
    db.searchShared('products', q, { fields: ['name', 'desc'], limit: 60 })
      .then((rows) => alive && setResults(rows || []))
      .catch(() => alive && setResults([]))
      .finally(() => alive && setLoading(false))
    return () => {
      alive = false
    }
  }, [q])

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-6xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        {!q ? (
          <div>
            <h1 className="font-display text-lg font-extrabold text-stone-900">دوّر على أي منتج</h1>
            <p className="text-[12px] text-stone-500 mt-0.5">اكتب اسم المنتج في خانة البحث فوق</p>
            <div className="mt-4 flex flex-wrap gap-2">
              {SUGGESTIONS.map((s) => (
                <Link
                  key={s}
                  to={`/search?q=${encodeURIComponent(s)}`}
                  className="rounded-full border border-stone-200 bg-white px-3.5 py-2 text-[12px] font-bold text-stone-700 hover:border-primary/40 active:scale-95 transition"
                >
                  {s}
                </Link>
              ))}
            </div>
          </div>
        ) : loading ? (
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
            {Array.from({ length: 8 }).map((_, i) => (
              <div key={i} className="h-56 animate-pulse rounded-2xl bg-stone-100" />
            ))}
          </div>
        ) : results.length === 0 ? (
          <div className="rounded-3xl border border-dashed border-stone-300 py-16 text-center">
            <SearchIcon size={32} className="mx-auto text-stone-300" />
            <p className="mt-3 text-sm font-bold text-stone-700">مفيش نتائج لـ «{q}»</p>
            <p className="text-[12px] text-stone-500 mt-1">جرّب كلمة أبسط زي «زيت» أو «أرز»</p>
            <Link to="/categories" className="mt-4 inline-block rounded-full bg-primary px-5 py-2.5 text-[13px] font-bold text-white active:scale-95 transition">
              اتفرج على الأقسام
            </Link>
          </div>
        ) : (
          <>
            <div className="mb-3 text-[12px] text-stone-500">
              نتائج البحث عن «<span className="font-bold text-stone-700">{q}</span>» — {results.length} صنف
            </div>
            <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
              {results.map((p, i) => (
                <ProductCard key={p.id || p.sku} product={p} index={i} />
              ))}
            </div>
          </>
        )}
      </div>
    </>
  )
}
