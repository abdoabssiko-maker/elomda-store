import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowRight, Search as SearchIcon } from 'lucide-react'
import Header from '../components/Header'
import ProductCard from '../components/ProductCard'
import CategoryImage from '../components/CategoryImage'
import { catBySlug, groupByName } from '../shop'
import { useLiveShared } from '../lib/useLive'

export default function CategoryPage({ search, onSearchChange }) {
  const { slug } = useParams()
  const cat = catBySlug(slug)
  const { data, loading } = useLiveShared('products', { filters: { cat: slug }, order: 'name' })
  const products = Array.isArray(data) ? data : []

  const groups = useMemo(() => groupByName(products), [products])
  const [active, setActive] = useState('all')

  useEffect(() => {
    setActive('all')
  }, [slug])

  const shown = active === 'all' ? groups : groups.filter((g) => g.key === active)
  let cardIndex = 0

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-6xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        <div className="flex items-center gap-2 mb-3">
          <Link to="/categories" className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-600 active:scale-90 transition">
            <ArrowRight size={18} />
          </Link>
          <div className={`flex min-w-0 items-center gap-2 rounded-full bg-gradient-to-br ${cat.tint} ring-1 ${cat.ring} ps-1 pe-3 py-1`}>
            <CategoryImage category={cat} size={26} iconSize={14} className="shrink-0 rounded-full ring-1 ring-white/70" />
            <span className="truncate text-[12.5px] font-bold text-stone-700">{cat.name}</span>
          </div>
          <span className="text-[11.5px] text-stone-500">
            {loading ? '' : `${products.length} صنف${groups.length > 1 ? ` · ${groups.length} مجموعة` : ''}`}
          </span>
        </div>

        {loading ? (
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
            {Array.from({ length: 8 }).map((_, i) => (
              <div key={i} className="h-56 animate-pulse rounded-2xl bg-stone-100" />
            ))}
          </div>
        ) : products.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-stone-300 py-14 text-center">
            <SearchIcon size={30} className="mx-auto text-stone-300" />
            <p className="mt-2 text-sm font-bold text-stone-600">لسه مفيش منتجات في القسم ده</p>
            <p className="text-[12px] text-stone-400 mt-0.5">جرّب قسم تاني من صفحة الأقسام</p>
          </div>
        ) : (
          <>
            {groups.length > 1 && (
              <div className="-mx-3 mb-4 overflow-x-auto px-3 md:mx-0 md:px-0 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden">
                <div className="flex w-max gap-1.5 md:w-auto md:flex-wrap">
                  <button
                    onClick={() => setActive('all')}
                    className={`shrink-0 rounded-full px-3.5 py-1.5 text-[12px] font-bold transition active:scale-95 ${
                      active === 'all'
                        ? 'bg-primary text-white shadow-sm'
                        : 'border border-stone-200 bg-white text-stone-600 hover:border-primary/40'
                    }`}
                  >
                    الكل
                  </button>
                  {groups.map((g) => (
                    <button
                      key={g.key}
                      onClick={() => setActive(active === g.key ? 'all' : g.key)}
                      className={`shrink-0 rounded-full px-3.5 py-1.5 text-[12px] font-bold transition active:scale-95 ${
                        active === g.key
                          ? 'bg-primary text-white shadow-sm'
                          : 'border border-stone-200 bg-white text-stone-600 hover:border-primary/40'
                      }`}
                    >
                      {g.key}
                      <span className={`ms-1.5 text-[10.5px] font-bold ${active === g.key ? 'text-white/70' : 'text-stone-400'}`}>
                        {g.items.length}
                      </span>
                    </button>
                  ))}
                </div>
              </div>
            )}

            <div className="space-y-6">
              {shown.map((g) => (
                <section key={g.key}>
                  <div className="mb-2 flex items-center gap-2">
                    <h2 className="text-[13.5px] font-extrabold text-stone-800">{g.key}</h2>
                    <span className="rounded-full bg-stone-100 px-2 py-0.5 text-[10.5px] font-bold text-stone-500">{g.items.length}</span>
                    <span className="h-px flex-1 bg-stone-200/80" />
                  </div>
                  <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
                    {g.items.map((p) => {
                      const i = cardIndex++
                      return <ProductCard key={p.id || p.sku} product={p} index={i} />
                    })}
                  </div>
                </section>
              ))}
            </div>
          </>
        )}
      </div>
    </>
  )
}
