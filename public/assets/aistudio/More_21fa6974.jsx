import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Package, MapPin, Headphones, Info, ChevronLeft, Trash2, Check, AlertCircle, Store, Settings2, Lock } from 'lucide-react'
import Header from '../components/Header'
import { LOGO_URL } from '../components/Header'
import { db } from '../lib/db'
import { auth } from '../lib/auth'
import { loadAddresses, saveAddresses, money, MIN_ORDER, FREE_DELIVERY_OVER } from '../shop'

export default function More({ search, onSearchChange }) {
  const [addresses, setAddresses] = useState(() => loadAddresses())
  const [showSupport, setShowSupport] = useState(false)
  const [showAbout, setShowAbout] = useState(false)
  const [msg, setMsg] = useState('')
  const [contact, setContact] = useState('')
  const [sent, setSent] = useState(false)
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')
  const [isOwner, setIsOwner] = useState(() => auth.isAppOwner())

  useEffect(() => {
    const unsub = auth.onAuthChange(() => setIsOwner(auth.isAppOwner()))
    return typeof unsub === 'function' ? unsub : undefined
  }, [])

  const removeAddress = (id) => {
    const next = addresses.filter((a) => a.id !== id)
    setAddresses(next)
    saveAddresses(next)
  }

  const sendSupport = async () => {
    setError('')
    if (msg.trim().length < 3) return setError('اكتب رسالتك الأول')
    setSending(true)
    try {
      await db.insertShared(
        'support',
        { message: msg.trim(), contact: contact.trim(), at: new Date().toISOString() },
        undefined,
        { groupId: 'key:customers', visibleTo: 'creator-and-admin' },
      )
      setSent(true)
      setMsg('')
      setContact('')
    } catch (e) {
      setError('مش قادرين نبعت الرسالة دلوقتي، جرّب تاني.')
    } finally {
      setSending(false)
    }
  }

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-3xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        {/* store card */}
        <div className="rise relative overflow-hidden rounded-3xl bg-secondary p-5 text-white">
          <div className="flex items-center gap-3">
            <div className="flex h-16 w-16 shrink-0 items-center justify-center rounded-2xl bg-white/95 p-1">
              <img src={LOGO_URL} alt="الشعار" className="h-full w-full object-contain" />
            </div>
            <div>
              <div className="font-display text-lg font-black leading-tight">عبدالسلام العمدة</div>
              <div className="text-[11.5px] text-white/70">تجارة المواد الغذائية بالجملة والتجزئة</div>
            </div>
          </div>
          <div className="mt-4 grid grid-cols-2 gap-2">
            <div className="rounded-xl bg-white/10 px-3 py-2">
              <div className="text-[10px] text-white/60">الحد الأدنى للطلب</div>
              <div className="font-display font-extrabold text-[13px]">{money(MIN_ORDER)}</div>
            </div>
            <div className="rounded-xl bg-white/10 px-3 py-2">
              <div className="text-[10px] text-white/60">توصيل مجاني فوق</div>
              <div className="font-display font-extrabold text-[13px]">{money(FREE_DELIVERY_OVER)}</div>
            </div>
          </div>
        </div>

        {/* quick links */}
        <div className="mt-4 overflow-hidden rounded-2xl border border-stone-200/80 bg-white card-shadow">
          {isOwner ? (
            <Link to="/admin" className="flex items-center gap-3 bg-primary/5 px-4 py-3.5 transition hover:bg-primary/10">
              <span className="flex h-9 w-9 items-center justify-center rounded-full bg-primary text-white">
                <Settings2 size={17} />
              </span>
              <span className="flex-1 text-[13px] font-extrabold text-primary">لوحة تحكم المتجر</span>
              <span className="text-[10.5px] font-bold text-primary/70">إضافة وتعديل</span>
              <ChevronLeft size={17} className="text-primary/60" />
            </Link>
          ) : (
            <button
              onClick={() => auth.signIn()}
              className="flex w-full items-center gap-3 px-4 py-3.5 text-right transition hover:bg-stone-50"
            >
              <span className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-500">
                <Lock size={16} />
              </span>
              <span className="flex-1 text-[12.5px] font-bold text-stone-700">دخول المالك لتعديل المتجر</span>
              <ChevronLeft size={17} className="text-stone-300" />
            </button>
          )}
          <div className="h-px bg-stone-100" />
          <Link to="/orders" className="flex items-center gap-3 px-4 py-3.5 hover:bg-stone-50 transition">
            <span className="flex h-9 w-9 items-center justify-center rounded-full bg-primary/10 text-primary">
              <Package size={17} />
            </span>
            <span className="flex-1 text-[13px] font-bold text-stone-800">سجل الطلبات السابقة</span>
            <ChevronLeft size={17} className="text-stone-300" />
          </Link>
          <div className="h-px bg-stone-100" />
          <button onClick={() => setShowSupport((v) => !v)} className="flex w-full items-center gap-3 px-4 py-3.5 hover:bg-stone-50 transition text-right">
            <span className="flex h-9 w-9 items-center justify-center rounded-full bg-secondary/10 text-secondary">
              <Headphones size={17} />
            </span>
            <span className="flex-1 text-[13px] font-bold text-stone-800">تواصل مع الدعم</span>
            <ChevronLeft size={17} className={`text-stone-300 transition-transform ${showSupport ? 'rotate-90' : ''}`} />
          </button>
          <div className="h-px bg-stone-100" />
          <button onClick={() => setShowAbout((v) => !v)} className="flex w-full items-center gap-3 px-4 py-3.5 hover:bg-stone-50 transition text-right">
            <span className="flex h-9 w-9 items-center justify-center rounded-full bg-stone-100 text-stone-600">
              <Info size={17} />
            </span>
            <span className="flex-1 text-[13px] font-bold text-stone-800">عن المتجر</span>
            <ChevronLeft size={17} className={`text-stone-300 transition-transform ${showAbout ? 'rotate-90' : ''}`} />
          </button>
        </div>

        {/* support panel */}
        {showSupport && (
          <div className="rise mt-3 rounded-2xl border border-stone-200/80 bg-white p-4 card-shadow">
            {sent ? (
              <div className="flex items-center gap-2 rounded-xl bg-emerald-50 px-3 py-3 text-[12.5px] font-bold text-emerald-700">
                <Check size={16} /> وصلتنا رسالتك، هنرد عليك في أقرب وقت.
              </div>
            ) : (
              <div className="space-y-2.5">
                <p className="text-[12px] text-stone-500">اسأل عن أي منتج أو اطلب صنف مش موجود — هنرد عليك.</p>
                <textarea
                  value={msg}
                  onChange={(e) => setMsg(e.target.value)}
                  rows={3}
                  placeholder="رسالتك"
                  className="w-full resize-none rounded-xl border border-stone-200 bg-stone-50/60 px-3 py-2.5 text-[13px] outline-none focus:border-primary/50 focus:bg-white focus:ring-4 focus:ring-primary/10 transition"
                />
                <input
                  value={contact}
                  onChange={(e) => setContact(e.target.value)}
                  placeholder="رقم موبايلك (اختياري)"
                  className="w-full rounded-xl border border-stone-200 bg-stone-50/60 px-3 py-2.5 text-[13px] outline-none focus:border-primary/50 focus:bg-white focus:ring-4 focus:ring-primary/10 transition"
                />
                {error && (
                  <div className="flex items-center gap-1.5 rounded-xl bg-red-50 px-2.5 py-2 text-[11.5px] text-red-700">
                    <AlertCircle size={14} /> {error}
                  </div>
                )}
                <button
                  onClick={sendSupport}
                  disabled={sending}
                  className="w-full rounded-full bg-primary py-3 text-[13px] font-bold text-white disabled:opacity-50 active:scale-[0.99] transition"
                >
                  {sending ? 'بنبعت…' : 'إرسال الرسالة'}
                </button>
              </div>
            )}
          </div>
        )}

        {/* about panel */}
        {showAbout && (
          <div className="rise mt-3 rounded-2xl border border-stone-200/80 bg-white p-4 card-shadow text-[12.5px] leading-relaxed text-stone-600">
            <div className="flex items-center gap-2 font-bold text-stone-800 mb-1.5">
              <Store size={16} className="text-primary" /> تجارة المواد الغذائية
            </div>
            متجر عبدالسلام العمدة بيوفّر البقالة والمواد الغذائية بالقطعة أو الكرتونة، بأسعار جملة للكميات. الطلب بيتم بالدفع عند الاستلام، والتوصيل خلال 24 ساعة داخل المدينة.
            <div className="mt-2 rounded-xl bg-amber-50 px-3 py-2 text-[11.5px] text-amber-800">
              استبدال أو إرجاع أي صنف تالف أو منتهي الصلاحية عند الاستلام فورًا.
            </div>
          </div>
        )}

        {/* addresses */}
        <div className="mt-4">
          <div className="flex items-center gap-2 mb-2">
            <MapPin size={16} className="text-primary" />
            <h2 className="font-display text-[15px] font-extrabold text-stone-900">العناوين المحفوظة</h2>
          </div>
          {addresses.length === 0 ? (
            <div className="rounded-2xl border border-dashed border-stone-300 px-4 py-6 text-center text-[12px] text-stone-500">
              لما تعمل أول طلب وتحفظ العنوان، هيتخزن هنا للتسوّق السريع.
            </div>
          ) : (
            <div className="space-y-2">
              {addresses.map((a) => (
                <div key={a.id} className="flex items-start gap-2 rounded-2xl border border-stone-200/80 bg-white p-3 card-shadow">
                  <div className="min-w-0 flex-1">
                    <div className="text-[12.5px] font-bold text-stone-800">{a.name} · {a.phone}</div>
                    <div className="text-[11.5px] text-stone-500 leading-relaxed">{a.address}</div>
                  </div>
                  <button onClick={() => removeAddress(a.id)} className="text-stone-400 hover:text-red-600 active:scale-90 transition" aria-label="احذف العنوان">
                    <Trash2 size={16} />
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>

        <p className="mt-8 text-center text-[10.5px] text-stone-400">عبدالسلام العمدة · نسخة 1.0</p>
      </div>
    </>
  )
}
