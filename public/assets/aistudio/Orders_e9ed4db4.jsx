import { Link } from 'react-router-dom'
import { Package, ChevronLeft, Clock } from 'lucide-react'
import Header from '../components/Header'
import { useLiveShared } from '../lib/useLive'
import { money } from '../shop'

const STATUS = {
  new: { label: 'جديد', cls: 'bg-amber-50 text-amber-700 ring-amber-200' },
  confirmed: { label: 'مؤكد', cls: 'bg-sky-50 text-sky-700 ring-sky-200' },
  delivered: { label: 'تم التوصيل', cls: 'bg-emerald-50 text-emerald-700 ring-emerald-200' },
  cancelled: { label: 'ملغي', cls: 'bg-stone-100 text-stone-600 ring-stone-200' },
}

const fmt = (iso) => {
  try {
    return new Date(iso).toLocaleDateString('ar-EG-u-nu-latn', { day: 'numeric', month: 'long', year: 'numeric' })
  } catch {
    return ''
  }
}

export default function Orders({ search, onSearchChange }) {
  const { data, loading } = useLiveShared('orders', { order: '-createdAt', limit: 50 })
  const orders = Array.isArray(data) ? data : []

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-3xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        <div className="flex items-center gap-2 mb-1">
          <Link to="/more" className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-600 active:scale-90 transition md:hidden">
            <ChevronLeft size={18} className="rotate-180" />
          </Link>
          <h1 className="font-display text-xl md:text-2xl font-black text-stone-900">سجل الطلبات</h1>
        </div>
        <p className="text-[12px] text-stone-500 mb-4">كل طلباتك من الجهاز ده في مكان واحد</p>

        {loading ? (
          <div className="space-y-2">
            {[0, 1, 2].map((i) => (
              <div key={i} className="h-24 animate-pulse rounded-2xl bg-stone-100" />
            ))}
          </div>
        ) : orders.length === 0 ? (
          <div className="rounded-3xl border border-dashed border-stone-300 py-16 text-center">
            <Package size={34} className="mx-auto text-stone-300" />
            <p className="mt-3 text-sm font-bold text-stone-700">لسه مفيش طلبات</p>
            <p className="text-[12px] text-stone-500 mt-1">أول طلب ليك هيتسجل هنا</p>
            <Link to="/categories" className="mt-4 inline-block rounded-full bg-primary px-5 py-2.5 text-[13px] font-bold text-white active:scale-95 transition">
              ابدأ التسوّق
            </Link>
          </div>
        ) : (
          <div className="space-y-2.5">
            {orders.map((o) => {
              const st = STATUS[o.status] || STATUS.new
              const items = Array.isArray(o.items) ? o.items : []
              return (
                <div key={o.id} className="rounded-2xl border border-stone-200/80 bg-white p-3.5 card-shadow">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <span className="font-display font-extrabold text-[13.5px] text-secondary">{o.code || o.id?.slice(-6)}</span>
                      <span className={`rounded-full px-2 py-0.5 text-[10.5px] font-bold ring-1 ${st.cls}`}>{st.label}</span>
                    </div>
                    <span className="font-display font-extrabold text-[14px] text-primary">{money(o.total)}</span>
                  </div>
                  <div className="mt-1.5 flex items-center gap-1 text-[11px] text-stone-500">
                    <Clock size={12} />
                    {fmt(o.placedAt || o.createdAt)}
                    <span className="mx-1">·</span>
                    {o.count || items.length} صنف
                  </div>
                  <div className="mt-2 text-[11.5px] text-stone-600 leading-relaxed line-clamp-2">
                    {items.map((l) => `${l.qty}× ${l.name} (${l.unitLabel})`).join(' · ')}
                  </div>
                  {o.address && <div className="mt-1.5 text-[11px] text-stone-400">📍 {o.address}</div>}
                </div>
              )
            })}
          </div>
        )}
      </div>
    </>
  )
}
