import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Minus, Plus, Trash2, ShoppingBag, Check, MapPin, Wallet, AlertCircle, ArrowRight } from 'lucide-react'
import Header from '../components/Header'
import ProductThumb from '../components/ProductThumb'
import { useCart } from '../hooks/useCart'
import { db } from '../lib/db'
import { useLiveShared } from '../lib/useLive'
import {
  money,
  deliveryFor,
  MIN_ORDER,
  FREE_DELIVERY_OVER,
  DELIVERY_FEE,
  loadAddresses,
  saveAddresses,
  limitFor,
  limitFromLine,
  unitStock,
  numOrNull,
} from '../shop'

export default function Cart({ search, onSearchChange }) {
  const { items, setQty, remove, clear, count, subtotal } = useCart()
  const [name, setName] = useState('')
  const [phone, setPhone] = useState('')
  const [address, setAddress] = useState('')
  const [notes, setNotes] = useState('')
  const [addresses, setAddresses] = useState(() => loadAddresses())
  const [remember, setRemember] = useState(true)
  const [placing, setPlacing] = useState(false)
  const [error, setError] = useState('')
  const [done, setDone] = useState(null)

  /* أحدث مخزون وحد أقصى للطلب من الكتالوج — عشان لو المالك غيّرهم بعد ما الصنف اتحط في السلة */
  const { data: catalog } = useLiveShared('products')
  const productBySku = useMemo(() => {
    const map = {}
    if (Array.isArray(catalog)) catalog.forEach((p) => { if (p && p.sku) map[p.sku] = p })
    return map
  }, [catalog])

  /* أقصى كمية مسموحة (مخزون + حد أقصى للطلب) — بيطبق في الخلفية */
  const limitOf = (line) => {
    const p = productBySku[line.sku]
    return p ? limitFor(p, line.unitLabel) : limitFromLine(line)
  }

  /* الكمية المتاحة — بتستخدم في الخلفية فقط لتطبيق الحدود بدون إظهار أرقام */
  const stockOf = (line) => {
    const p = productBySku[line.sku]
    return p ? unitStock(p, line.unitLabel) : numOrNull(line.stock)
  }

  const delivery = deliveryFor(subtotal)
  const total = subtotal + delivery
  const belowMin = subtotal > 0 && subtotal < MIN_ORDER

  const placeOrder = async () => {
    setError('')
    if (!name.trim()) return setError('اكتب اسم المستلم')
    if (!/^[0-9+\s-]{8,}$/.test(phone.trim())) return setError('اكتب رقم موبايل صحيح')
    if (!address.trim()) return setError('اكتب عنوان التوصيل أو اسم المنطقة')
    if (belowMin) return setError(`الحد الأدنى للطلب ${money(MIN_ORDER)}`)
    /* المخزون: لو الكمية أكبر من المتاح بنوقف الطلب ونقول للعميل */
    for (const l of items) {
      const stock = stockOf(l)
      if (stock !== null && l.qty > stock) {
        return setError(
          stock <= 0
            ? `${l.name} خلص من المخزون — شيله من السلة`
            : `الكمية المطلوبة من ${l.name} أكبر من المتاح حاليًا — قلل الكمية`,
        )
      }
    }

    /* الحد الأقصى للطلب: بيطبق بهدوء عند تسجيل الطلب */
    const orderItems = items.map((l) => {
      const cap = limitOf(l)
      return cap !== null && l.qty > cap ? { ...l, qty: cap } : l
    })
    const orderCount = orderItems.reduce((s, l) => s + l.qty, 0)
    const orderSubtotal = orderItems.reduce((s, l) => s + l.price * l.qty, 0)
    const orderDelivery = deliveryFor(orderSubtotal)
    const orderTotal = orderSubtotal + orderDelivery

    setPlacing(true)
    try {
      const code = 'OM' + String(Date.now()).slice(-6)
      await db.insertShared(
        'orders',
        {
          code,
          customer: name.trim(),
          phone: phone.trim(),
          address: address.trim(),
          notes: notes.trim(),
          items: orderItems,
          count: orderCount,
          subtotal: orderSubtotal,
          delivery: orderDelivery,
          total: orderTotal,
          payment: 'الدفع عند الاستلام',
          status: 'new',
          placedAt: new Date().toISOString(),
        },
        undefined,
        { groupId: 'key:customers', visibleTo: 'creator-and-admin' },
      )

      if (remember) {
        const next = [{ id: Date.now(), name: name.trim(), phone: phone.trim(), address: address.trim() }, ...addresses].slice(0, 6)
        setAddresses(next)
        saveAddresses(next)
      }

      setDone({ code, total: orderTotal })
      clear()
    } catch (e) {
      setError('مش قادرين نسجّل الطلب دلوقتي. جرّب تاني بعد لحظات.')
    } finally {
      setPlacing(false)
    }
  }

  if (done) {
    return (
      <>
        <Header search={search} onSearchChange={onSearchChange} />
        <div className="mx-auto w-full max-w-md px-4 pt-12 pb-28 text-center">
          <div className="pop mx-auto flex h-20 w-20 items-center justify-center rounded-full bg-emerald-50 text-emerald-600 ring-8 ring-emerald-50/60">
            <Check size={38} strokeWidth={3} />
          </div>
          <h1 className="mt-5 font-display text-2xl font-black text-stone-900">تم تسجيل طلبك</h1>
          <p className="mt-1.5 text-[13px] text-stone-600 leading-relaxed">
            هنكلمك على رقمك لتأكيد الطلب والتوصيل. الدفع عند الاستلام.
          </p>
          <div className="mt-5 rounded-2xl border border-stone-200 bg-white p-4 card-shadow">
            <div className="flex items-center justify-between text-[13px]">
              <span className="text-stone-500">رقم الطلب</span>
              <span className="font-display font-extrabold text-secondary">{done.code}</span>
            </div>
            <div className="mt-2 flex items-center justify-between text-[13px]">
              <span className="text-stone-500">الإجمالي</span>
              <span className="font-display font-extrabold text-primary">{money(done.total)}</span>
            </div>
          </div>
          <div className="mt-5 flex gap-2">
            <Link to="/orders" className="flex-1 rounded-full bg-secondary py-3 text-[13px] font-bold text-white active:scale-95 transition">
              سجل الطلبات
            </Link>
            <Link to="/" className="flex-1 rounded-full border border-stone-200 bg-white py-3 text-[13px] font-bold text-stone-700 active:scale-95 transition">
              الرئيسية
            </Link>
          </div>
        </div>
      </>
    )
  }

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-5xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        <div className="flex items-center gap-2 mb-3">
          <Link to="/categories" className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-600 active:scale-90 transition">
            <ArrowRight size={18} />
          </Link>
          <h1 className="font-display text-xl font-black text-stone-900">سلة المشتريات</h1>
          <span className="ms-auto text-[12px] text-stone-500">{count} صنف</span>
        </div>

        {items.length === 0 ? (
          <div className="rounded-3xl border border-dashed border-stone-300 py-16 text-center">
            <ShoppingBag size={34} className="mx-auto text-stone-300" />
            <p className="mt-3 text-sm font-bold text-stone-700">السلة فاضية</p>
            <p className="text-[12px] text-stone-500 mt-1">ابدأ من الأقسام وأضف اللي محتاجه</p>
            <Link to="/categories" className="mt-4 inline-block rounded-full bg-primary px-5 py-2.5 text-[13px] font-bold text-white active:scale-95 transition">
              تسوّق دلوقتي
            </Link>
          </div>
        ) : (
          <div className="grid md:grid-cols-[1.4fr_1fr] gap-4 md:gap-6 items-start">
            {/* items */}
            <div className="space-y-2">
              {items.map((l) => {
                const cap = limitOf(l)
                const atMax = cap !== null && l.qty >= cap
                const stock = stockOf(l)
                const overStock = stock !== null && l.qty > stock
                return (
                  <div key={l.key} className="rounded-2xl border border-stone-200/80 bg-white p-2.5 card-shadow">
                    <div className="flex items-center gap-2.5">
                      <ProductThumb product={l} className="h-14 w-14 shrink-0 rounded-xl" emojiClassName="text-2xl" />
                      <div className="min-w-0 flex-1">
                        <Link to={`/product/${l.sku}`} className="block text-[13px] font-bold text-stone-800 leading-snug line-clamp-2">
                          {l.name}
                        </Link>
                        <div className="mt-0.5 text-[11px] text-stone-500">
                          {l.unitLabel} · {money(l.price)}
                        </div>
                      </div>
                      <div className="flex flex-col items-end gap-1.5">
                        <div className="flex items-center rounded-full border border-stone-200">
                          <button onClick={() => setQty(l.key, l.qty - 1, cap)} className="h-8 w-8 flex items-center justify-center text-stone-600 active:scale-90 transition" aria-label="أقل">
                            <Minus size={14} />
                          </button>
                          <span className="w-7 text-center text-[13px] font-extrabold">{l.qty}</span>
                          <button
                            onClick={() => setQty(l.key, l.qty + 1, cap)}
                            disabled={atMax}
                            className="h-8 w-8 flex items-center justify-center text-stone-600 active:scale-90 transition disabled:opacity-30"
                            aria-label="أكثر"
                          >
                            <Plus size={14} />
                          </button>
                        </div>
                        <div className="flex items-center gap-2">
                          <span className="font-display text-[13px] font-extrabold text-secondary">{money(l.price * l.qty)}</span>
                          <button onClick={() => remove(l.key)} className="text-stone-400 hover:text-red-600 active:scale-90 transition" aria-label="احذف">
                            <Trash2 size={15} />
                          </button>
                        </div>
                      </div>
                    </div>
                    {overStock && (
                      <div className="mt-1.5 flex items-center gap-1 rounded-lg bg-red-50 px-2 py-1 text-[10.5px] font-bold text-red-700">
                        <AlertCircle size={12} className="shrink-0" />
                        الكمية أكبر من المتاح حاليًا
                        <button onClick={() => setQty(l.key, stock, cap)} className="ms-auto rounded-full bg-red-600 px-2 py-0.5 text-[10px] text-white active:scale-95">
                          عدّلها
                        </button>
                      </div>
                    )}
                  </div>
                )
              })}
              <button onClick={clear} className="w-full rounded-2xl py-2.5 text-[12px] font-bold text-stone-500 hover:text-red-600 transition">
                تفريغ السلة
              </button>
            </div>

            {/* checkout */}
            <div className="space-y-3">
              <div className="rounded-2xl border border-stone-200/80 bg-white p-4 card-shadow">
                <div className="flex justify-between text-[13px] text-stone-600">
                  <span>إجمالي الأصناف</span>
                  <span className="font-bold text-stone-800">{money(subtotal)}</span>
                </div>
                <div className="mt-1.5 flex justify-between text-[13px] text-stone-600">
                  <span>التوصيل</span>
                  <span className="font-bold text-stone-800">{delivery === 0 ? 'مجانًا' : money(delivery)}</span>
                </div>
                {delivery !== 0 && (
                  <p className="mt-1 text-[11px] text-primary/80">
                    التوصيل مجاني للطلبات فوق {money(FREE_DELIVERY_OVER)}
                  </p>
                )}
                <div className="mt-3 border-t border-dashed border-stone-200 pt-3 flex items-baseline justify-between">
                  <span className="text-[13px] font-bold text-stone-800">الإجمالي</span>
                  <span className="font-display text-xl font-black text-primary">{money(total)}</span>
                </div>
                <div className="mt-2 flex items-center gap-1.5 rounded-xl bg-secondary/5 px-2.5 py-2 text-[11.5px] font-bold text-secondary">
                  <Wallet size={14} /> الدفع عند الاستلام
                </div>
                {belowMin && (
                  <div className="mt-2 flex items-start gap-1.5 rounded-xl bg-amber-50 px-2.5 py-2 text-[11.5px] text-amber-800">
                    <AlertCircle size={14} className="mt-0.5 shrink-0" />
                    الحد الأدنى للطلب {money(MIN_ORDER)} — ناقصك {money(MIN_ORDER - subtotal)}
                  </div>
                )}
              </div>

              <div className="rounded-2xl border border-stone-200/80 bg-white p-4 card-shadow space-y-2.5">
                <div className="flex items-center gap-1.5 text-[12.5px] font-bold text-stone-800">
                  <MapPin size={15} className="text-primary" /> بيانات التوصيل
                </div>

                {addresses.length > 0 && (
                  <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-1">
                    {addresses.map((a) => (
                      <button
                        key={a.id}
                        onClick={() => {
                          setName(a.name)
                          setPhone(a.phone)
                          setAddress(a.address)
                        }}
                        className="shrink-0 rounded-full bg-stone-100 px-3 py-1.5 text-[11px] font-bold text-stone-600 hover:bg-stone-200 transition"
                      >
                        {a.address.slice(0, 22)}
                      </button>
                    ))}
                  </div>
                )}

                <input
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="اسم المستلم"
                  className="w-full rounded-xl border border-stone-200 bg-stone-50/60 px-3 py-2.5 text-[13px] outline-none focus:border-primary/50 focus:bg-white focus:ring-4 focus:ring-primary/10 transition"
                />
                <input
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  inputMode="tel"
                  placeholder="رقم الموبايل"
                  className="w-full rounded-xl border border-stone-200 bg-stone-50/60 px-3 py-2.5 text-[13px] outline-none focus:border-primary/50 focus:bg-white focus:ring-4 focus:ring-primary/10 transition"
                />
                <textarea
                  value={address}
                  onChange={(e) => setAddress(e.target.value)}
                  rows={2}
                  placeholder="العنوان بالتفصيل (المحافظة / المنطقة / الشارع)"
                  className="w-full resize-none rounded-xl border border-stone-200 bg-stone-50/60 px-3 py-2.5 text-[13px] outline-none focus:border-primary/50 focus:bg-white focus:ring-4 focus:ring-primary/10 transition"
                />
                <textarea
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                  rows={2}
                  placeholder="ملاحظات للتاجر (اختياري)"
                  className="w-full resize-none rounded-xl border border-stone-200 bg-stone-50/60 px-3 py-2.5 text-[13px] outline-none focus:border-primary/50 focus:bg-white focus:ring-4 focus:ring-primary/10 transition"
                />
                <label className="flex items-center gap-2 text-[11.5px] text-stone-600">
                  <input type="checkbox" checked={remember} onChange={(e) => setRemember(e.target.checked)} className="h-4 w-4 accent-primary" />
                  احفظ العنوان لطلباتي الجاية
                </label>

                {error && (
                  <div className="flex items-start gap-1.5 rounded-xl bg-red-50 px-2.5 py-2 text-[11.5px] text-red-700">
                    <AlertCircle size={14} className="mt-0.5 shrink-0" />
                    {error}
                  </div>
                )}

                <button
                  onClick={placeOrder}
                  disabled={placing || belowMin}
                  className="w-full rounded-full bg-primary py-3.5 text-[14px] font-bold text-white shadow-lg shadow-primary/25 disabled:opacity-50 active:scale-[0.99] transition"
                >
                  {placing ? 'بنثبّت الطلب…' : 'تأكيد الطلب'}
                </button>
                <p className="text-center text-[10.5px] text-stone-400">بالضغط على تأكيد الطلب، هنكلمك للتأكيد قبل التوصيل.</p>
              </div>
            </div>
          </div>
        )}
      </div>
    </>
  )
}
