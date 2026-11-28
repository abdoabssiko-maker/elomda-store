import { Link } from 'react-router-dom'
import { ChevronLeft } from 'lucide-react'
import Header from '../components/Header'
import CategoryImage from '../components/CategoryImage'
import { CATEGORIES } from '../shop'
import { useProducts } from '../hooks/useProducts'

export default function Categories({ search, onSearchChange }) {
  const { products, loading } = useProducts()

  const counts = products.reduce((acc, p) => {
    acc[p.cat] = (acc[p.cat] || 0) + 1
    return acc
  }, {})

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-6xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        <div className="mb-3 md:mb-5">
          <h1 className="font-display text-xl md:text-2xl font-black text-stone-900">كل الأقسام</h1>
          <p className="text-[12px] md:text-sm text-stone-500 mt-0.5">اختار القسم وابدأ التسوّق مباشرة</p>
        </div>

        <div className="grid grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-2.5 md:gap-4">
          {CATEGORIES.map((c, i) => (
            <Link
              key={c.slug}
              to={`/category/${c.slug}`}
              className="rise group relative flex flex-col overflow-hidden rounded-2xl bg-white border border-stone-200/80 card-shadow hover:border-primary/40 hover:shadow-lg active:scale-[0.97] transition"
              style={{ animationDelay: `${i * 40}ms` }}
            >
              <div className="relative aspect-square overflow-hidden bg-stone-100">
                <CategoryImage
                  category={c}
                  iconSize={26}
                  className="h-full w-full"
                  imgClassName="transition-transform duration-500 group-hover:scale-110"
                />
                <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-black/55 via-black/5 to-transparent" />
                <span className="absolute inset-x-2 bottom-2 rounded-full bg-white/85 backdrop-blur text-center text-[9.5px] font-bold text-stone-700 py-0.5">
                  {loading ? '…' : `${counts[c.slug] || 0} صنف`}
                </span>
              </div>
              <div className="px-1.5 py-2">
                <h2 className="text-center text-[11px] md:text-[13px] font-bold leading-tight text-stone-800 line-clamp-2 min-h-[28px]">
                  {c.name}
                </h2>
              </div>
            </Link>
          ))}
        </div>

        <Link
          to="/offers"
          className="mt-5 flex items-center justify-between rounded-2xl bg-secondary px-4 py-3.5 text-white active:scale-[0.99] transition"
        >
          <div>
            <div className="font-display font-extrabold text-[15px]">عروض الباقات والكميات</div>
            <div className="text-[11.5px] text-white/75">وفّر أكتر لما تشتري بالكرتونة</div>
          </div>
          <ChevronLeft size={20} />
        </Link>

        <p className="mt-5 text-center text-[9.5px] leading-relaxed text-stone-400">
          صور الأقسام من Pixabay — {CATEGORIES.map((c) => c.credit).filter(Boolean).join(' · ')}
        </p>
      </div>
    </>
  )
}
