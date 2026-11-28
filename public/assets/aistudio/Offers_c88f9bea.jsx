import { BadgePercent, Package } from 'lucide-react'
import Header from '../components/Header'
import ProductCard from '../components/ProductCard'
import { useOffers } from '../hooks/useProducts'
import { money, FREE_DELIVERY_OVER } from '../shop'

export default function Offers({ search, onSearchChange }) {
  const { offers, loading } = useOffers()

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-6xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        <div className="rise overflow-hidden rounded-3xl bg-gradient-to-l from-primary to-[#8f3410] p-5 md:p-7 text-white">
          <div className="flex items-center gap-2">
            <BadgePercent size={22} />
            <h1 className="font-display text-xl md:text-2xl font-black">عروض العمدة</h1>
          </div>
          <p className="mt-1.5 text-[12.5px] md:text-sm text-white/85 max-w-lg leading-relaxed">
            خصومات على الباقات والكميات — كل ما تزيد الوحدة (قطعة ← كرتونة) السعر ينزل أكتر. التوصيل مجاني فوق {money(FREE_DELIVERY_OVER)}.
          </p>
        </div>

        <div className="mt-5 flex items-center justify-between">
          <h2 className="font-display text-lg font-extrabold text-stone-900">عروض متاحة</h2>
          <span className="text-[11.5px] text-stone-500">{loading ? '…' : `${offers.length} صنف`}</span>
        </div>

        {loading ? (
          <div className="mt-3 grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="h-56 animate-pulse rounded-2xl bg-stone-100" />
            ))}
          </div>
        ) : offers.length === 0 ? (
          <div className="mt-3 rounded-2xl border border-dashed border-stone-300 py-14 text-center">
            <Package size={30} className="mx-auto text-stone-300" />
            <p className="mt-2 text-sm font-bold text-stone-600">مفيش عروض حالياً</p>
            <p className="text-[12px] text-stone-400 mt-0.5">تابعنا، العروض بتتجدد كل أسبوع</p>
          </div>
        ) : (
          <div className="mt-3 grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
            {offers.map((p, i) => (
              <ProductCard key={p.id || p.sku} product={p} index={i} />
            ))}
          </div>
        )}

        <div className="mt-6 rounded-2xl bg-secondary/5 border border-secondary/15 p-4">
          <div className="flex items-center gap-2 text-secondary font-bold text-[13px]">
            <Package size={16} /> خصم الكميات للجملة
          </div>
          <p className="mt-1 text-[12px] leading-relaxed text-stone-600">
            لو بتشتري بكميات للمحل أو المطعم، اختار وحدة «كرتونة» أو «بالة» من صفحة المنتج والسعر بيتحسب تلقائيًا.
          </p>
        </div>
      </div>
    </>
  )
}
