import { useEffect, useMemo, useState } from 'react'
import { createPortal } from 'react-dom'
import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Plus,
  Pencil,
  Trash2,
  Save,
  X,
  Search,
  Package,
  ShoppingBag,
  Lock,
  Check,
  MapPin,
  AlertCircle,
  Star,
  BadgePercent,
  Minus,
  ImagePlus,
  RefreshCw,
} from 'lucide-react'
import { auth } from '../lib/auth'
import { db } from '../lib/db'
import { storage } from '../lib/storage'
import { useLiveShared } from '../lib/useLive'
import ProductThumb from '../components/ProductThumb'
import { shrinkImage } from '../imageResize'
import { CATEGORIES, catBySlug, money, productUnits, basePrice, numOrNull, productMaxQty, unitStock } from '../shop'

const STATUS_LIST = [
  { key: 'new', label: 'جديد', cls: 'bg-amber-50 text-amber-700 ring-amber-200' },
  { key: 'confirmed', label: 'مؤكد', cls: 'bg-sky-50 text-sky-700 ring-sky-200' },
  { key: 'delivered', label: 'تم التوصيل', cls: 'bg-emerald-50 text-emerald-700 ring-emerald-200' },
  { key: 'cancelled', label: 'ملغي', cls: 'bg-stone-100 text-stone-600 ring-stone-200' },
]
const statusOf = (k) => STATUS_LIST.find((s) => s.key === k) || STATUS_LIST[0]

const fmtDate = (iso) => {
  try {
    return new Date(iso).toLocaleString('ar-EG-u-nu-latn', { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' })
  } catch {
    return ''
  }
}

const blankProduct = () => ({
  name: '',
  cat: CATEGORIES[0].slug,
  emoji: '🛍️',
  sku: '',
  image: '',
  desc: '',
  units: [{ label: 'قطعة', price: '', stock: '' }],
  maxQty: '',
  offer: false,
  oldPrice: '',
  best: false,
})

function Field({ label, children, hint }) {
  return (
    <label className="block">
      <span className="mb-1 block text-[11.5px] font-bold text-stone-600">{label}</span>
      {children}
      {hint && <span className="mt-1 block text-[10.5px] text-stone-400">{hint}</span>}
    </label>
  )
}

const inputCls =
  'w-full rounded-xl border border-stone-200 bg-stone-50/70 px-3 py-2.5 text-[13px] text-stone-800 outline-none transition focus:border-primary/50 focus:bg-white focus:ring-4 focus:ring-primary/10'

function ProductEditor({ initial, isNew, onClose, onSaved }) {
  const [form, setForm] = useState(() => ({ ...blankProduct(), ...(initial || {}) }))
  const [units, setUnits] = useState(() => {
    const u = Array.isArray(initial?.units) && initial.units.length ? initial.units : [{ label: 'قطعة', price: '' }]
    return u.map((x) => ({
      label: x.label || '',
      price: x.price === 0 ? '0' : String(x.price ?? ''),
      stock: numOrNull(x.stock) === null ? '' : String(x.stock),
    }))
  })
  const [saving, setSaving] = useState(false)
  const [uploading, setUploading] = useState(false)
  const [error, setError] = useState('')

  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }))

  const pickImage = async (e) => {
    const file = e.target.files && e.target.files[0]
    if (e.target) e.target.value = ''
    if (!file) return
    setError('')
    setUploading(true)
    try {
      const blob = await shrinkImage(file)
      const name = `omda-${Date.now().toString(36)}.jpg`
      const { url } = await storage.upload(blob, name)
      set('image', url)
    } catch (err) {
      const code = err && err.code
      if (code === 'PAYLOAD_TOO_LARGE') setError('الصورة كبيرة جدًا — اختار صورة أصغر')
      else setError('رفع الصورة ما تم. جرّب تاني بعد لحظة.')
    } finally {
      setUploading(false)
    }
  }
  const setUnit = (i, k, v) => setUnits((u) => u.map((x, idx) => (idx === i ? { ...x, [k]: v } : x)))
  const addUnit = () => setUnits((u) => [...u, { label: '', price: '', stock: '' }])
  const removeUnit = (i) => setUnits((u) => (u.length <= 1 ? u : u.filter((_, idx) => idx !== i)))

  const save = async () => {
    setError('')
    if (!form.name.trim()) return setError('اكتب اسم الصنف')
    const cleanUnits = units
      .filter((u) => u.label.trim() && String(u.price).trim() !== '')
      .map((u) => {
        const s = numOrNull(u.stock)
        return { label: u.label.trim(), price: Number(u.price) || 0, stock: s === null ? null : Math.max(0, Math.floor(s)) }
      })
    if (!cleanUnits.length) return setError('أضف وحدة بيع واحدة على الأقل مع سعرها')
    const maxQ = numOrNull(form.maxQty)
    if (maxQ !== null && maxQ <= 0) return setError('الحد الأقصى للطلب لازم يكون رقم أكبر من صفر')

    const sku = (form.sku || '').trim() || `omda-${Date.now().toString(36)}`
    const payload = {
      name: form.name.trim(),
      cat: form.cat,
      emoji: (form.emoji || '🛍️').trim() || '🛍️',
      sku,
      image: (form.image || '').trim() || null,
      desc: (form.desc || '').trim(),
      units: cleanUnits,
      maxQty: maxQ === null ? null : Math.floor(maxQ),
      best: !!form.best,
      offer: !!form.offer,
      oldPrice: form.offer && String(form.oldPrice).trim() !== '' ? Number(form.oldPrice) || 0 : null,
    }

    setSaving(true)
    try {
      if (isNew) {
        await db.insertShared('products', payload, undefined, { visibleTo: 'public' })
      } else {
        await db.updateShared('products', initial.id, payload)
      }
      onSaved?.()
      onClose()
    } catch (e) {
      setError('الحفظ ما تم. جرّب تاني بعد لحظة.')
    } finally {
      setSaving(false)
    }
  }

  const host = typeof document !== 'undefined' ? document.getElementById('app-shell') || document.body : null
  if (!host) return null

  return createPortal(
    <div
      className="fixed inset-0 z-40 flex items-end justify-center bg-stone-900/50 backdrop-blur-sm md:items-center"
      style={{ height: 'var(--visual-height, 100dvh)' }}
      onClick={onClose}
    >
      <div
        className="w-full max-w-lg overflow-y-auto rounded-t-3xl bg-white p-4 shadow-2xl md:rounded-3xl md:p-6"
        style={{ maxHeight: 'calc(var(--visual-height, 100dvh) - 1.5rem)' }}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-3 flex items-center justify-between">
          <h3 className="font-display text-[16px] font-black text-stone-900">{isNew ? 'صنف جديد' : 'تعديل الصنف'}</h3>
          <button onClick={onClose} className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-600 active:scale-90" aria-label="إغلاق">
            <X size={17} />
          </button>
        </div>

        <div className="space-y-3">
          <Field label="اسم الصنف">
            <input value={form.name} onChange={(e) => set('name', e.target.value)} className={inputCls} placeholder="مثال: زيت عباد الشمس 1 لتر" />
          </Field>

          <div className="grid grid-cols-2 gap-2.5">
            <Field label="القسم">
              <select value={form.cat} onChange={(e) => set('cat', e.target.value)} className={inputCls}>
                {CATEGORIES.map((c) => (
                  <option key={c.slug} value={c.slug}>
                    {c.name}
                  </option>
                ))}
              </select>
            </Field>
            <Field label="الأيقونة" hint="إيموجي واحد">
              <input value={form.emoji} onChange={(e) => set('emoji', e.target.value)} className={inputCls} placeholder="🛍️" />
            </Field>
          </div>

          <Field label="صورة الصنف" hint="اختار صورة من صور جهازك — لو مفيش صورة هيظهر الإيموجي">
            <div className="flex items-center gap-2.5">
              <ProductThumb product={form} className="h-20 w-20 shrink-0 rounded-2xl ring-1 ring-stone-200" emojiClassName="text-3xl" />
              <div className="flex min-w-0 flex-1 flex-col gap-1.5">
                <label
                  className={`flex items-center justify-center gap-1.5 rounded-full px-3 py-2.5 text-[12px] font-bold transition active:scale-[0.99] ${
                    uploading ? 'bg-stone-100 text-stone-400' : 'bg-primary/10 text-primary'
                  }`}
                >
                  <input type="file" accept="image/*" className="hidden" onChange={pickImage} disabled={uploading} />
                  {form.image ? <RefreshCw size={14} /> : <ImagePlus size={14} />}
                  {uploading ? 'بنرفع الصورة…' : form.image ? 'تغيير الصورة' : 'اختار صورة من الجهاز'}
                </label>
                {form.image && !uploading && (
                  <button
                    onClick={() => set('image', '')}
                    className="rounded-full border border-stone-200 px-3 py-2 text-[11.5px] font-bold text-stone-500 active:scale-95"
                  >
                    شيل الصورة وارجع للإيموجي
                  </button>
                )}
              </div>
            </div>
          </Field>

          <Field label="الوصف (اختياري)">
            <textarea
              value={form.desc}
              onChange={(e) => set('desc', e.target.value)}
              rows={2}
              className={`${inputCls} resize-none`}
              placeholder="تفاصيل سريعة عن الصنف"
            />
          </Field>

          <div>
            <div className="mb-1.5 flex items-center justify-between">
              <span className="text-[11.5px] font-bold text-stone-600">وحدات البيع والأسعار</span>
              <button onClick={addUnit} className="flex items-center gap-1 rounded-full bg-primary/10 px-2.5 py-1 text-[11px] font-bold text-primary active:scale-95">
                <Plus size={13} strokeWidth={3} /> وحدة
              </button>
            </div>
            <div className="space-y-2">
              {units.map((u, i) => (
                <div key={i} className="rounded-xl border border-stone-200 bg-stone-50/40 p-2">
                  <div className="flex items-center gap-1.5">
                    <input
                      value={u.label}
                      onChange={(e) => setUnit(i, 'label', e.target.value)}
                      placeholder="قطعة / كرتونة / كيلو"
                      className={`${inputCls} flex-1 bg-white`}
                    />
                    <button
                      onClick={() => removeUnit(i)}
                      disabled={units.length <= 1}
                      className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-stone-400 transition active:scale-90 disabled:opacity-30 hover:text-red-600"
                      aria-label="احذف الوحدة"
                    >
                      <Minus size={16} />
                    </button>
                  </div>
                  <div className="mt-1.5 grid grid-cols-2 gap-1.5">
                    <label className="block">
                      <span className="mb-1 block text-[10px] font-bold text-stone-500">السعر</span>
                      <input
                        value={u.price}
                        onChange={(e) => setUnit(i, 'price', e.target.value)}
                        inputMode="decimal"
                        placeholder="0"
                        className={`${inputCls} bg-white text-center font-display font-bold`}
                      />
                    </label>
                    <label className="block">
                      <span className="mb-1 block text-[10px] font-bold text-stone-500">المخزون المتاح</span>
                      <input
                        value={u.stock}
                        onChange={(e) => setUnit(i, 'stock', e.target.value)}
                        inputMode="numeric"
                        placeholder="غير محدود"
                        className={`${inputCls} bg-white text-center font-display font-bold`}
                      />
                    </label>
                  </div>
                </div>
              ))}
            </div>
            <p className="mt-1.5 text-[10.5px] leading-relaxed text-stone-400">
              سيب خانة المخزون فاضية لو الصنف غير محدود. لما المخزون يوصل صفر، الصنف هيتقفل في المتجر تلقائيًا.
            </p>
          </div>

          <Field
            label="الحد الأقصى للطلب من الصنف"
            hint="أقصى كمية يقدر العميل يطلبها من الصنف في الطلب الواحد — سيبها فاضية لو مفيش حد أقصى"
          >
            <input
              value={form.maxQty}
              onChange={(e) => set('maxQty', e.target.value)}
              inputMode="numeric"
              placeholder="مثال: 10"
              className={inputCls}
            />
          </Field>

          <div className="grid grid-cols-2 gap-2.5">
            <button
              onClick={() => set('offer', !form.offer)}
              className={`flex items-center justify-between rounded-xl border px-3 py-2.5 text-[12px] font-bold transition ${
                form.offer ? 'border-red-300 bg-red-50 text-red-700' : 'border-stone-200 bg-white text-stone-600'
              }`}
            >
              <span className="flex items-center gap-1.5">
                <BadgePercent size={15} /> عليه عرض
              </span>
              {form.offer && <Check size={15} />}
            </button>
            <button
              onClick={() => set('best', !form.best)}
              className={`flex items-center justify-between rounded-xl border px-3 py-2.5 text-[12px] font-bold transition ${
                form.best ? 'border-primary bg-primary/10 text-primary' : 'border-stone-200 bg-white text-stone-600'
              }`}
            >
              <span className="flex items-center gap-1.5">
                <Star size={15} /> الأكثر مبيعاً
              </span>
              {form.best && <Check size={15} />}
            </button>
          </div>

          {form.offer && (
            <Field label="السعر قبل الخصم" hint="يظهر مشطوبًا بجانب السعر الحالي">
              <input
                value={form.oldPrice}
                onChange={(e) => set('oldPrice', e.target.value)}
                inputMode="decimal"
                className={inputCls}
                placeholder="مثال: 45"
              />
            </Field>
          )}
        </div>

        {error && (
          <div className="mt-3 flex items-center gap-1.5 rounded-xl bg-red-50 px-3 py-2 text-[11.5px] font-bold text-red-700">
            <AlertCircle size={14} /> {error}
          </div>
        )}

        <div className="mt-4 flex gap-2 pb-[calc(env(safe-area-inset-bottom,0px)+0.25rem)]">
          <button
            onClick={save}
            disabled={saving}
            className="flex flex-1 items-center justify-center gap-1.5 rounded-full bg-primary py-3 text-[13px] font-bold text-white shadow-lg shadow-primary/25 transition active:scale-[0.99] disabled:opacity-50"
          >
            <Save size={16} /> {saving ? 'بنحفظ…' : 'حفظ الصنف'}
          </button>
          <button onClick={onClose} className="rounded-full border border-stone-200 px-5 py-3 text-[13px] font-bold text-stone-600 active:scale-95">
            إلغاء
          </button>
        </div>
      </div>
    </div>,
    host,
  )
}

function ProductRow({ product, onEdit, onDelete, deleting }) {
  const cat = catBySlug(product.cat)
  const units = productUnits(product)
  const stockParts = units
    .map((u) => ({ label: u.label, stock: unitStock(product, u.label) }))
    .filter((u) => u.stock !== null)
  const outOfStock =
    units.length > 0 && units.every((u) => unitStock(product, u.label) === 0)
  const maxQty = productMaxQty(product)
  return (
    <div className="flex items-center gap-2.5 rounded-2xl border border-stone-200/80 bg-white p-2.5 card-shadow">
      <ProductThumb product={product} className="h-12 w-12 shrink-0 rounded-xl" emojiClassName="text-xl" />
      <div className="min-w-0 flex-1">
        <div className="flex items-center gap-1.5">
          <h4 className="truncate text-[12.5px] font-bold text-stone-800">{product.name}</h4>
          {product.offer && <span className="shrink-0 rounded-full bg-red-600 px-1.5 py-0.5 text-[9px] font-bold text-white">خصم</span>}
          {product.best && <Star size={11} className="shrink-0 text-primary" fill="currentColor" />}
        </div>
        <div className="mt-0.5 flex flex-wrap items-center gap-x-1.5 text-[10.5px] text-stone-500">
          <span className="truncate">{cat.name}</span>
          <span>·</span>
          <span className="font-display font-bold text-primary">{money(basePrice(product))}</span>
          <span>·</span>
          <span>{units.length} وحدة</span>
          {maxQty !== null && (
            <>
              <span>·</span>
              <span className="rounded-full bg-secondary/10 px-1.5 py-0.5 font-bold text-secondary">أقصى {maxQty} للطلب</span>
            </>
          )}
        </div>
        <div className="mt-1 flex flex-wrap items-center gap-1">
          {outOfStock ? (
            <span className="rounded-full bg-red-600 px-1.5 py-0.5 text-[9.5px] font-bold text-white">خلص من المخزون</span>
          ) : stockParts.length ? (
            stockParts.map((u) => (
              <span
                key={u.label}
                className={`rounded-full px-1.5 py-0.5 text-[9.5px] font-bold ${
                  u.stock <= 5 ? 'bg-amber-50 text-amber-700' : 'bg-emerald-50 text-emerald-700'
                }`}
              >
                {u.label}: {u.stock}
              </span>
            ))
          ) : (
            <span className="text-[9.5px] text-stone-400">المخزون غير محدد</span>
          )}
        </div>
      </div>
      <button
        onClick={() => onEdit(product)}
        className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-stone-100 text-stone-600 transition active:scale-90 hover:bg-stone-200"
        aria-label="تعديل"
      >
        <Pencil size={15} />
      </button>
      <button
        onClick={() => onDelete(product)}
        disabled={deleting === product.id}
        className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-red-50 text-red-600 transition active:scale-90 disabled:opacity-40"
        aria-label="حذف"
      >
        <Trash2 size={15} />
      </button>
    </div>
  )
}

function OrdersTab({ orders, onStatus, savingId }) {
  if (!orders.length) {
    return (
      <div className="rounded-3xl border border-dashed border-stone-300 py-16 text-center">
        <ShoppingBag size={32} className="mx-auto text-stone-300" />
        <p className="mt-3 text-[13px] font-bold text-stone-700">لسه مفيش طلبات</p>
      </div>
    )
  }
  return (
    <div className="grid gap-2.5 md:grid-cols-2">
      {orders.map((o) => {
        const st = statusOf(o.status)
        const items = Array.isArray(o.items) ? o.items : []
        return (
          <div key={o.id} className="rounded-2xl border border-stone-200/80 bg-white p-3.5 card-shadow">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <span className="font-display text-[13.5px] font-extrabold text-secondary">{o.code || o.id?.slice(-6)}</span>
                <span className={`rounded-full px-2 py-0.5 text-[10px] font-bold ring-1 ${st.cls}`}>{st.label}</span>
              </div>
              <span className="font-display text-[14px] font-extrabold text-primary">{money(o.total)}</span>
            </div>

            <div className="mt-1.5 text-[11.5px] font-bold text-stone-800">
              {o.customer} · <a href={`tel:${o.phone}`} className="text-primary underline-offset-2 hover:underline">{o.phone}</a>
            </div>
            <div className="mt-0.5 flex items-start gap-1 text-[11px] text-stone-500">
              <MapPin size={12} className="mt-0.5 shrink-0" /> {o.address}
            </div>
            {o.notes && <div className="mt-1 rounded-lg bg-amber-50 px-2 py-1.5 text-[11px] text-amber-800">ملاحظة: {o.notes}</div>}

            <div className="mt-2 rounded-xl bg-stone-50 px-2.5 py-2 text-[11px] leading-relaxed text-stone-600">
              {items.map((l) => `${l.qty}× ${l.name} (${l.unitLabel})`).join(' · ')}
            </div>
            <div className="mt-1 text-[10.5px] text-stone-400">{fmtDate(o.placedAt || o.createdAt)} · {o.count || items.length} صنف</div>

            <div className="mt-2.5 flex flex-wrap gap-1.5">
              {STATUS_LIST.map((s) => {
                const active = (o.status || 'new') === s.key
                return (
                  <button
                    key={s.key}
                    onClick={() => onStatus(o, s.key)}
                    disabled={active || savingId === o.id}
                    className={`rounded-full px-2.5 py-1.5 text-[11px] font-bold transition active:scale-95 disabled:opacity-100 ${
                      active ? 'bg-secondary text-white' : 'bg-stone-100 text-stone-600 hover:bg-stone-200'
                    }`}
                  >
                    {s.label}
                  </button>
                )
              })}
            </div>
          </div>
        )
      })}
    </div>
  )
}

export default function Admin() {
  const [isOwner, setIsOwner] = useState(() => auth.isAppOwner())
  const [tab, setTab] = useState('products')
  const [q, setQ] = useState('')
  const [editor, setEditor] = useState(null) // { isNew, initial }
  const [confirmDel, setConfirmDel] = useState(null)
  const [deleting, setDeleting] = useState(null)
  const [savingId, setSavingId] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const unsub = auth.onAuthChange(() => setIsOwner(auth.isAppOwner()))
    return typeof unsub === 'function' ? unsub : undefined
  }, [])

  const { data: productData, loading: loadingProducts } = useLiveShared('products', { order: 'name' })
  const { data: orderData, loading: loadingOrders } = useLiveShared('orders', { order: '-createdAt', limit: 100 })

  const products = useMemo(() => (Array.isArray(productData) ? productData : []), [productData])
  const orders = useMemo(() => (Array.isArray(orderData) ? orderData : []), [orderData])

  const filtered = useMemo(() => {
    const s = q.trim()
    if (!s) return products
    return products.filter(
      (p) =>
        (p.name || '').includes(s) ||
        (p.sku || '').toLowerCase().includes(s.toLowerCase()) ||
        (catBySlug(p.cat).name || '').includes(s),
    )
  }, [products, q])

  const offerCount = products.filter((p) => p.offer).length
  const newOrders = orders.filter((o) => (o.status || 'new') === 'new').length

  const signIn = async () => {
    await auth.signIn()
    setIsOwner(auth.isAppOwner())
  }

  const doDelete = async () => {
    if (!confirmDel) return
    setDeleting(confirmDel.id)
    setError('')
    try {
      await db.deleteShared('products', confirmDel.id)
      setConfirmDel(null)
    } catch (e) {
      setError('الحذف ما تم. جرّب تاني.')
    } finally {
      setDeleting(null)
    }
  }

  const changeStatus = async (order, status) => {
    setSavingId(order.id)
    setError('')
    try {
      await db.updateShared('orders', order.id, { status })
    } catch (e) {
      setError('تغيير الحالة ما تم. جرّب تاني.')
    } finally {
      setSavingId(null)
    }
  }

  return (
    <div className="min-h-full">
      <header className="sticky top-0 z-20 border-b border-stone-200/70 bg-white/95 pt-[env(safe-area-inset-top,0px)] backdrop-blur">
        <div className="mx-auto flex w-full max-w-5xl items-center gap-2 px-3 py-2.5 md:px-8">
          <Link to="/more" className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-600 transition active:scale-90" aria-label="رجوع">
            <ArrowRight size={18} />
          </Link>
          <div className="leading-tight">
            <h1 className="font-display text-[16px] font-black text-stone-900">لوحة تحكم المتجر</h1>
            <p className="text-[10.5px] text-stone-500">تعديل المنتجات والطلبات بنفسك</p>
          </div>
        </div>
      </header>

      <div className="mx-auto w-full max-w-5xl px-3 pt-3 pb-28 md:px-8 md:pb-12">
        {!isOwner ? (
          <div className="rise mx-auto mt-10 max-w-sm rounded-3xl border border-stone-200 bg-white p-6 text-center card-shadow">
            <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-secondary/10 text-secondary">
              <Lock size={24} />
            </div>
            <h2 className="mt-4 font-display text-lg font-black text-stone-900">لوحة التحكم للمالك</h2>
            <p className="mt-1.5 text-[12.5px] leading-relaxed text-stone-500">
              سجّل دخول بحساب المالك عشان تعدّل الأسعار والأصناف وتتابع الطلبات.
            </p>
            <button
              onClick={signIn}
              className="mt-4 w-full rounded-full bg-primary py-3 text-[13px] font-bold text-white shadow-lg shadow-primary/25 active:scale-[0.99]"
            >
              تسجيل الدخول
            </button>
          </div>
        ) : (
          <>
            {/* stats */}
            <div className="grid grid-cols-3 gap-2 md:gap-3">
              <div className="rounded-2xl border border-stone-200/80 bg-white px-3 py-2.5 card-shadow">
                <div className="flex items-center gap-1 text-[10px] text-stone-500">
                  <Package size={12} /> الأصناف
                </div>
                <div className="font-display text-lg font-black text-stone-900">{products.length}</div>
              </div>
              <div className="rounded-2xl border border-stone-200/80 bg-white px-3 py-2.5 card-shadow">
                <div className="flex items-center gap-1 text-[10px] text-stone-500">
                  <BadgePercent size={12} /> عليها عرض
                </div>
                <div className="font-display text-lg font-black text-red-600">{offerCount}</div>
              </div>
              <div className="rounded-2xl border border-stone-200/80 bg-white px-3 py-2.5 card-shadow">
                <div className="flex items-center gap-1 text-[10px] text-stone-500">
                  <ShoppingBag size={12} /> طلبات جديدة
                </div>
                <div className="font-display text-lg font-black text-primary">{newOrders}</div>
              </div>
            </div>

            {/* tabs */}
            <div className="mt-3 flex gap-1.5 rounded-full bg-stone-100 p-1">
              <button
                onClick={() => setTab('products')}
                className={`flex-1 rounded-full py-2 text-[12.5px] font-bold transition ${
                  tab === 'products' ? 'bg-white text-stone-900 shadow-sm' : 'text-stone-500'
                }`}
              >
                المنتجات
              </button>
              <button
                onClick={() => setTab('orders')}
                className={`flex-1 rounded-full py-2 text-[12.5px] font-bold transition ${
                  tab === 'orders' ? 'bg-white text-stone-900 shadow-sm' : 'text-stone-500'
                }`}
              >
                الطلبات {newOrders > 0 && <span className="text-red-600">({newOrders})</span>}
              </button>
            </div>

            {error && (
              <div className="mt-3 flex items-center gap-1.5 rounded-xl bg-red-50 px-3 py-2 text-[11.5px] font-bold text-red-700">
                <AlertCircle size={14} /> {error}
              </div>
            )}

            {tab === 'products' ? (
              <>
                <div className="mt-3 flex items-center gap-2">
                  <label className="flex h-11 flex-1 items-center gap-2 rounded-full border border-stone-200 bg-stone-50/80 px-3.5 focus-within:border-primary/50 focus-within:bg-white">
                    <Search size={16} className="shrink-0 text-stone-400" />
                    <input
                      value={q}
                      onChange={(e) => setQ(e.target.value)}
                      placeholder="دوّر على صنف بالاسم أو القسم"
                      className="min-w-0 flex-1 bg-transparent text-[12.5px] outline-none placeholder:text-stone-400"
                    />
                  </label>
                  <button
                    onClick={() => setEditor({ isNew: true, initial: null })}
                    className="flex h-11 shrink-0 items-center gap-1 rounded-full bg-primary px-3.5 text-[12.5px] font-bold text-white shadow-lg shadow-primary/25 transition active:scale-95"
                  >
                    <Plus size={16} strokeWidth={3} /> صنف
                  </button>
                </div>

                {loadingProducts ? (
                  <div className="mt-3 space-y-2">
                    {[0, 1, 2, 3].map((i) => (
                      <div key={i} className="h-16 animate-pulse rounded-2xl bg-stone-100" />
                    ))}
                  </div>
                ) : filtered.length === 0 ? (
                  <div className="mt-3 rounded-2xl border border-dashed border-stone-300 py-12 text-center text-[12.5px] text-stone-500">
                    مفيش صنف بالاسم ده
                  </div>
                ) : (
                  <div className="mt-3 grid gap-2 md:grid-cols-2">
                    {filtered.map((p) => (
                      <ProductRow
                        key={p.id}
                        product={p}
                        deleting={deleting}
                        onEdit={(prod) => setEditor({ isNew: false, initial: prod })}
                        onDelete={(prod) => setConfirmDel(prod)}
                      />
                    ))}
                  </div>
                )}
              </>
            ) : loadingOrders ? (
              <div className="mt-3 space-y-2">
                {[0, 1].map((i) => (
                  <div key={i} className="h-32 animate-pulse rounded-2xl bg-stone-100" />
                ))}
              </div>
            ) : (
              <div className="mt-3">
                <OrdersTab orders={orders} onStatus={changeStatus} savingId={savingId} />
              </div>
            )}
          </>
        )}
      </div>

      {editor && (
        <ProductEditor
          isNew={editor.isNew}
          initial={editor.initial}
          onClose={() => setEditor(null)}
          onSaved={() => setError('')}
        />
      )}

      {confirmDel && typeof document !== 'undefined' &&
        createPortal(
          <div
            className="fixed inset-0 z-40 flex items-end justify-center bg-stone-900/50 backdrop-blur-sm md:items-center"
            style={{ height: 'var(--visual-height, 100dvh)' }}
            onClick={() => setConfirmDel(null)}
          >
            <div
              className="w-full max-w-sm rounded-t-3xl bg-white p-5 md:rounded-3xl"
              onClick={(e) => e.stopPropagation()}
            >
              <h3 className="font-display text-[15px] font-black text-stone-900">تحذف «{confirmDel.name}»؟</h3>
              <p className="mt-1 text-[12px] leading-relaxed text-stone-500">
                الصنف هيتشال من المتجر نهائيًا ومش هيتاح للعملاء تاني.
              </p>
              <div className="mt-4 flex gap-2 pb-[calc(env(safe-area-inset-bottom,0px)+0.25rem)]">
                <button
                  onClick={doDelete}
                  disabled={!!deleting}
                  className="flex-1 rounded-full bg-red-600 py-3 text-[13px] font-bold text-white active:scale-[0.99] disabled:opacity-50"
                >
                  أيوه، احذف
                </button>
                <button onClick={() => setConfirmDel(null)} className="rounded-full border border-stone-200 px-5 py-3 text-[13px] font-bold text-stone-600 active:scale-95">
                  إلغاء
                </button>
              </div>
            </div>
          </div>,
          document.getElementById('app-shell') || document.body,
        )}
    </div>
  )
}
