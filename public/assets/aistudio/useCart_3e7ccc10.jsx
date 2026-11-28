import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { basePrice, productUnits, limitFor, limitFromLine, unitStock, productMaxQty } from '../shop'

const CART_KEY = 'omda_cart_v1'
const FAV_KEY = 'omda_fav_v1'

const CartContext = createContext(null)

function read(key, fallback) {
  try {
    const raw = localStorage.getItem(key)
    if (!raw) return fallback
    const val = JSON.parse(raw)
    return val ?? fallback
  } catch {
    return fallback
  }
}

function write(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value))
  } catch {
    /* ignore */
  }
}

const lineKey = (sku, unitLabel) => `${sku}::${unitLabel}`

export function CartProvider({ children }) {
  const [items, setItems] = useState(() => read(CART_KEY, []))
  const [favorites, setFavorites] = useState(() => read(FAV_KEY, []))
  const [flash, setFlash] = useState(null)

  useEffect(() => write(CART_KEY, items), [items])
  useEffect(() => write(FAV_KEY, favorites), [favorites])
  useEffect(() => {
    if (!flash) return
    const t = setTimeout(() => setFlash(null), 1800)
    return () => clearTimeout(t)
  }, [flash])

  const api = useMemo(() => {
    const add = (product, unitLabel, qty = 1) => {
      const units = productUnits(product)
      const unit = units.find((u) => u.label === unitLabel) || units[0]
      const key = lineKey(product.sku, unit.label)
      const limit = limitFor(product, unit.label)
      const existing = items.find((l) => l.key === key)
      const current = existing ? existing.qty : 0

      if (limit !== null && limit <= 0) {
        setFlash({ text: `${product.name} خلص من المخزون`, warn: true })
        return
      }

      const base = {
        key,
        sku: product.sku,
        name: product.name,
        emoji: product.emoji || '🛍️',
        image: product.image || null,
        cat: product.cat,
        unitLabel: unit.label,
        price: Number(unit.price) || 0,
        stock: unitStock(product, unit.label),
        max: productMaxQty(product),
      }

      let nextQty = current + qty
      if (limit !== null && nextQty > limit) {
        /* الحدود بتطبق في الخلفية بدون ما تظهر للعميل */
        nextQty = limit
      }
      if (nextQty <= 0) return

      if (existing) setItems(items.map((l) => (l.key === key ? { ...l, ...base, qty: nextQty } : l)))
      else setItems([...items, { ...base, qty: nextQty }])

      setFlash({ text: `أضفت ${product.name} (${unit.label})` })
    }

    /* limit: أقصى كمية أحدث (من الكتالوج) — لو مش موجود بنستخدم المخزون المحفوظ في السطر */
    const setQty = (key, qty, limit) => {
      const line = items.find((l) => l.key === key)
      if (!line) return
      const cap = limit === undefined ? limitFromLine(line) : limit

      if (qty <= 0) {
        setItems(items.filter((l) => l.key !== key))
        return
      }
      if (cap !== null && cap <= 0) {
        setFlash({ text: `${line.name} خلص من المخزون`, warn: true })
        return
      }
      if (cap !== null && qty > cap) {
        setItems(items.map((l) => (l.key === key ? { ...l, qty: cap } : l)))
        return
      }
      setItems(items.map((l) => (l.key === key ? { ...l, qty } : l)))
    }

    const remove = (key) => setItems((prev) => prev.filter((l) => l.key !== key))
    const clear = () => setItems([])

    const toggleFav = (sku) =>
      setFavorites((prev) => (prev.includes(sku) ? prev.filter((s) => s !== sku) : [...prev, sku]))

    const isFav = (sku) => favorites.includes(sku)

    const count = items.reduce((s, l) => s + l.qty, 0)
    const subtotal = items.reduce((s, l) => s + l.price * l.qty, 0)

    return { items, add, setQty, remove, clear, count, subtotal, favorites, toggleFav, isFav, flash, setFlash }
  }, [items, favorites, flash])

  return <CartContext.Provider value={api}>{children}</CartContext.Provider>
}

export function useCart() {
  const ctx = useContext(CartContext)
  if (!ctx) throw new Error('useCart must be used inside CartProvider')
  return ctx
}

export { basePrice }
