export const CURRENCY = 'ج.م'

export const DELIVERY_FEE = 25
export const FREE_DELIVERY_OVER = 3000
export const MIN_ORDER = 2000

export const WHATSAPP_ORDERS = null // set a number like '201012345678' to enable the WhatsApp hand-off

const IMG = (id) => `https://api.whacka.app/storage/v1/object/public/app-images/3c1da487-70a2-4232-a450-9a3d2552eff6/${id}`

export const CATEGORIES = [
  {
    slug: 'oils', name: 'زيوت وسمن', emoji: '🫗', accent: 'text-amber-700', tint: 'from-amber-50 to-amber-100', ring: 'ring-amber-200/60',
    image: IMG('8d0c033b-664e-41f6-8078-84d7869882d3.jpg'), credit: 'stevepb',
  },
  {
    slug: 'drinks', name: 'مشروبات غازية وعصائر', emoji: '🥤', accent: 'text-orange-600', tint: 'from-orange-50 to-orange-100', ring: 'ring-orange-200/60',
    image: IMG('d0e5fae1-867f-4fae-acdd-bc9b4a15853d.jpg'), credit: 'igorovsyannykov',
  },
  {
    slug: 'staples', name: 'سكر ودقيق وأرز', emoji: '🍚', accent: 'text-stone-600', tint: 'from-stone-50 to-stone-200', ring: 'ring-stone-200/60',
    image: IMG('9eff5bfb-1518-47ad-ac34-1866657f31ad.jpg'), credit: 'congerdesign',
  },
  {
    slug: 'pasta', name: 'مكرونة وشعرية', emoji: '🍝', accent: 'text-yellow-700', tint: 'from-yellow-50 to-yellow-100', ring: 'ring-yellow-200/60',
    image: IMG('abc69d92-12f9-46d9-a898-dc7d720c86f0.jpg'), credit: 'JESHOOTS-com',
  },
  {
    slug: 'noodles', name: 'نودلز', emoji: '🍜', accent: 'text-lime-700', tint: 'from-lime-50 to-lime-100', ring: 'ring-lime-200/60',
    image: IMG('9cd7286d-f71f-4c30-8357-ba77179df7b4.jpg'), credit: 'nickhvk',
  },
  {
    slug: 'sauces', name: 'صلصة وكاتشب ومايونيز', emoji: '🍅', accent: 'text-red-600', tint: 'from-red-50 to-red-100', ring: 'ring-red-200/60',
    image: IMG('f5950991-d87f-4ee9-9c98-c20758680b2c.jpg'), credit: 'markusspiske',
  },
  {
    slug: 'broth', name: 'مرقة وخلطات', emoji: '🥣', accent: 'text-teal-700', tint: 'from-teal-50 to-teal-100', ring: 'ring-teal-200/60',
    image: IMG('e209a68c-5320-4de7-956c-fa0598c6b20e.jpg'), credit: 'Daria-Yakovleva',
  },
  {
    slug: 'hot', name: 'شاي وبن ومشروبات ساخنة', emoji: '☕', accent: 'text-emerald-700', tint: 'from-emerald-50 to-emerald-100', ring: 'ring-emerald-200/60',
    image: IMG('a7c8366c-746c-44d3-9a8f-024b26efcd38.jpg'), credit: 'cocoparisienne',
  },
  {
    slug: 'chips', name: 'شيبسي وسناكس', emoji: '🍟', accent: 'text-orange-600', tint: 'from-yellow-50 to-orange-100', ring: 'ring-orange-200/60',
    image: IMG('bf0b1ace-7842-4fe8-be41-d53016da5e32.jpg'), credit: '9699804',
  },
  {
    slug: 'snacks', name: 'بسكويت وشوكولاتة', emoji: '🍫', accent: 'text-rose-600', tint: 'from-rose-50 to-rose-100', ring: 'ring-rose-200/60',
    image: IMG('26c9dffb-29dd-4930-a1b8-db099fa5d782.jpg'), credit: 'WikimediaImages',
  },
  {
    slug: 'cleaning', name: 'منظفات وورقيات', emoji: '🧺', accent: 'text-sky-600', tint: 'from-sky-50 to-sky-100', ring: 'ring-sky-200/60',
    image: IMG('9bfdbb3f-a412-44e4-88c6-516d88d16808.jpg'), credit: 'tookapic',
  },
  {
    slug: 'dairy', name: 'ألبان وأجبان', emoji: '🧀', accent: 'text-indigo-600', tint: 'from-indigo-50 to-indigo-100', ring: 'ring-indigo-200/60',
    image: IMG('c292c16d-e7cb-4f7a-8f7e-53e56013d14e.jpg'), credit: 'DesignDrawArtes',
  },
]

export const catBySlug = (slug) =>
  CATEGORIES.find((c) => c.slug === slug) || { slug, name: slug, emoji: '🛍️', accent: 'text-stone-500', tint: 'from-stone-50 to-stone-100', ring: 'ring-stone-200/60' }

export const money = (n) => `${Number(n || 0).toLocaleString('en-US')} ${CURRENCY}`

export const basePrice = (p) => {
  const units = Array.isArray(p?.units) && p.units.length ? p.units : [{ price: p?.price || 0 }]
  return Math.min(...units.map((u) => Number(u.price) || 0))
}

export const productUnits = (p) => (Array.isArray(p?.units) && p.units.length ? p.units : [{ label: 'قطعة', price: Number(p?.price) || 0 }])

export const deliveryFor = (subtotal) => (subtotal >= FREE_DELIVERY_OVER || subtotal === 0 ? 0 : DELIVERY_FEE)

/* ── stock & max order per product ──
   stock: عدد متاح لكل وحدة بيع (فاضي = من غير حد)
   maxQty: أقصى كمية في الطلب للصنف الواحد (فاضي = من غير حد)          */
export const numOrNull = (v) => {
  if (v === null || v === undefined) return null
  if (typeof v === 'string' && v.trim() === '') return null
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

export const unitStock = (p, unitLabel) => {
  const units = productUnits(p)
  const u = units.find((x) => x.label === unitLabel) || units[0]
  const s = numOrNull(u?.stock)
  return s === null ? null : Math.max(0, Math.floor(s))
}

export const productMaxQty = (p) => {
  const m = numOrNull(p?.maxQty)
  return m !== null && m > 0 ? Math.floor(m) : null
}

/* أقصى كمية مسموحة لسطر واحد = الأقل بين المخزون والحد الأقصى للطلب */
export const limitFor = (p, unitLabel) => {
  const parts = [unitStock(p, unitLabel), productMaxQty(p)].filter((v) => v !== null)
  if (!parts.length) return null
  return Math.max(0, Math.floor(Math.min(...parts)))
}

export const limitFromLine = (line) => {
  const parts = [numOrNull(line?.stock), numOrNull(line?.max)].map((v) => (v === null ? null : Math.floor(v))).filter((v) => v !== null)
  if (!parts.length) return null
  return Math.max(0, Math.min(...parts))
}

export const LOW_STOCK = 5

/* ── تقسيم الأصناف داخل القسم حسب الاسم ──
   المجموعة = أول كلمة في اسم الصنف (صلصة، كاتشب، مايونيز…) */
export const nameGroupKey = (p) => {
  const n = String(p?.name || '').trim()
  if (!n) return 'أخرى'
  const first = n.split(/\s+/)[0].replace(/[^\p{L}\p{N}]/gu, '')
  return first || 'أخرى'
}

export function groupByName(products) {
  const map = new Map()
  for (const p of Array.isArray(products) ? products : []) {
    const key = nameGroupKey(p)
    if (!map.has(key)) map.set(key, [])
    map.get(key).push(p)
  }
  const groups = [...map.entries()].map(([key, items]) => ({
    key,
    items: items.sort((a, b) => String(a.name || '').localeCompare(String(b.name || ''), 'ar')),
  }))
  groups.sort((a, b) => a.key.localeCompare(b.key, 'ar'))
  return groups
}

/* ── saved addresses (device-local convenience, orders themselves live in the database) ── */
const ADDR_KEY = 'omda_addresses_v1'

export function loadAddresses() {
  try {
    const raw = localStorage.getItem(ADDR_KEY)
    const list = raw ? JSON.parse(raw) : []
    return Array.isArray(list) ? list : []
  } catch {
    return []
  }
}

export function saveAddresses(list) {
  try {
    localStorage.setItem(ADDR_KEY, JSON.stringify(list))
  } catch {
    /* ignore */
  }
}

export function orderCode(id) {
  return String(id || '').slice(-6).toUpperCase()
}
