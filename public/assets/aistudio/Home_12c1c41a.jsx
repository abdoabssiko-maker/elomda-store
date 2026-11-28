import { Link } from 'react-router-dom'
import { ChevronLeft, Truck, BadgeCheck, Wallet, ArrowLeft } from 'lucide-react'
import Header from '../components/Header'
import ProductCard from '../components/ProductCard'
import CategoryImage from '../components/CategoryImage'
import { CATEGORIES, money, MIN_ORDER, FREE_DELIVERY_OVER } from '../shop'
import { useProducts } from '../hooks/useProducts'

const HERO = 'https://api.whacka.app/storage/v1/object/public/app-images/projects/3c1da487-70a2-4232-a450-9a3d2552eff6/gen-cc89db24-1795429506500.webp'
const OFFERS_BANNER =
  'https://api.whacka.app/storage/v1/object/public/app-images/projects/3c1da487-70a2-4232-a450-9a3d2552eff6/gen-fd3f38d0-1795429505915.webp'

export default function Home({ search, onSearchChange }) {
  const { products, loading } = useProducts()

  const offers = products.filter((p) => p.offer)
  const best = products.filter((p) => p.best).slice(0, 10)

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-6xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        {/* HERO */}
        <section className="rise relative overflow-hidden rounded-[26px] bg-stone-900">
          <img src={HERO} alt="" className="absolute inset-0 h-full w-full object-cover object-left opacity-95" />
          <div className="relative min-h-[200px] md:min-h-[280px] flex flex-col justify-center p-5 md:p-9 bg-gradient-to-l from-black/75 via-black/45 to-black/10">
            <span className="w-fit rounded-full bg-white/15 backdrop-blur px-3 py-1 text-[11px] font-bold text-white/90 ring-1 ring-white/25">
              جملة وتجزئة · دفع عند الاستلام
            </span>
            <h1 className="mt-3 font-display text-2xl md:text-4xl font-black leading-tight text-white drop-shadow">
              بقالة البيت بأسعار العمدة
            </h1>
            <p className="mt-2 max-w-md text-[13px] md:text-[15px] text-white/85 leading-relaxed">
              اطلب بالقطعة أو العلبة أو الكرتونة الكاملة، وإحنا نوصّلك لحد الباب.
            </p>
            <div className="mt-4 flex flex-wrap gap-2">
              <Link
                to="/categories"
                className="inline-flex items-center gap-1.5 rounded-full bg-primary px-4 py-2.5 text-[13px] font-bold text-white shadow-lg shadow-primary/30 active:scale-95 transition"
              >
                تسوّق الأقسام
                <ArrowLeft size={16} />
              </Link>
              <Link
                to="/offers"
                className="inline-flex items-center gap-1.5 rounded-full bg-white/95 px-4 py-2.5 text-[13px] font-bold text-secondary active:scale-95 transition"
              >
                شوف العروض
              </Link>
            </div>
          </div>
        </section>

        {/* FEATURES */}
        <section className="mt-3 grid grid-cols-3 gap-2 md:gap-4">
          {[
            { icon: Wallet, title: 'دفع عند الاستلام', sub: 'كاش أو فيزا' },
            { icon: Truck, title: 'توصيل سريع', sub: 'خلال 24 ساعة' },
            { icon: BadgeCheck, title: 'أسعار جملة', sub: 'خصم على الكراتين' },
          ].map((f) => (
            <div key={f.title} className="rounded-2xl border border-stone-200/80 bg-white px-2 py-3 text-center card-shadow">
              <f.icon size={19} className="mx-auto text-primary" />
              <div className="mt-1.5 text-[11.5px] md:text-[13px] font-bold text-stone-800 leading-tight">{f.title}</div>
              <div className="text-[10px] md:text-[11px] text-stone-500">{f.sub}</div>
            </div>
          ))}
        </section>

        {/* CATEGORY PILLS */}
        <section className="mt-6">
          <div className="flex items-center justify-between mb-2.5">
            <h2 className="font-display text-lg md:text-xl font-extrabold text-stone-900">الأقسام</h2>
            <Link to="/categories" className="flex items-center gap-0.5 text-[12px] font-bold text-primary">
              الكل <ChevronLeft size={15} />
            </Link>
          </div>
          <div className="no-scrollbar -mx-3 md:mx-0 flex gap-2 overflow-x-auto px-3 md:px-0 pb-1">
            {CATEGORIES.map((c) => (
              <Link
                key={c.slug}
                to={`/category/${c.slug}`}
                className={`shrink-0 flex items-center gap-2 rounded-full bg-gradient-to-br ${c.tint} ring-1 ${c.ring} ps-1.5 pe-3 py-1.5 active:scale-95 transition-transform`}
              >
                <CategoryImage category={c} size={28} iconSize={15} className="rounded-full ring-1 ring-white/70" />
                <span className="text-[12px] font-bold text-stone-700 whitespace-nowrap">{c.name.split(' و')[0]}</span>
              </Link>
            ))}
          </div>
        </section>

        {/* QUICK OFFERS */}
        <section className="mt-6">
          <div className="flex items-center justify-between mb-2.5">
            <h2 className="font-display text-lg md:text-xl font-extrabold text-stone-900">عروض سريعة</h2>
            <Link to="/offers" className="flex items-center gap-0.5 text-[12px] font-bold text-primary">
              كل العروض <ChevronLeft size={15} />
            </Link>
          </div>
          {loading ? (
            <div className="flex gap-2 overflow-hidden">
              {[0, 1, 2].map((i) => (
                <div key={i} className="h-44 w-[42vw] max-w-[170px] shrink-0 animate-pulse rounded-2xl bg-stone-100" />
              ))}
            </div>
          ) : (
            <div className="no-scrollbar -mx-3 md:mx-0 flex gap-2.5 overflow-x-auto px-3 md:px-0 pb-1">
              {offers.slice(0, 8).map((p, i) => (
                <div key={p.id || p.sku} className="w-[42vw] max-w-[170px] shrink-0">
                  <ProductCard product={p} index={i} />
                </div>
              ))}
            </div>
          )}
        </section>

        {/* OFFERS BANNER */}
        <section className="mt-6">
          <Link to="/offers" className="relative block overflow-hidden rounded-[26px] bg-primary">
            <img src={OFFERS_BANNER} alt="" className="absolute inset-0 h-full w-full object-cover opacity-90" />
            <div className="relative flex min-h-[130px] md:min-h-[170px] flex-col justify-center bg-gradient-to-l from-black/70 via-black/35 to-transparent p-5 md:p-7">
              <div className="font-display text-xl md:text-3xl font-black text-white">خصم على الكميات</div>
              <p className="mt-1 text-[12px] md:text-sm text-white/85">كل ما تزيد الكرتونة… السعر ينزل أكتر.</p>
              <span className="mt-3 inline-flex w-fit items-center gap-1 rounded-full bg-white px-3.5 py-2 text-[12px] font-bold text-primary">
                اتفرج على العروض <ArrowLeft size={14} />
              </span>
            </div>
          </Link>
        </section>

        {/* BESTSELLERS */}
        <section className="mt-6">
          <div className="flex items-center justify-between mb-2.5">
            <h2 className="font-display text-lg md:text-xl font-extrabold text-stone-900">الأكثر مبيعاً</h2>
            <span className="text-[11px] text-stone-500">مختار لعملائنا</span>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
            {best.map((p, i) => (
              <ProductCard key={p.id || p.sku} product={p} index={i} />
            ))}
          </div>
        </section>

        <p className="mt-8 text-center text-[11px] text-stone-400">
          الحد الأدنى للطلب {money(MIN_ORDER)} · التوصيل مجاني فوق {money(FREE_DELIVERY_OVER)}
        </p>
      </div>
    </>
  )
}
