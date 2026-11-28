import { createPortal } from 'react-dom'
import { Link, useLocation } from 'react-router-dom'
import { ShoppingCart } from 'lucide-react'
import { useCart } from '../hooks/useCart'

export default function FloatingCart() {
  const { count } = useCart()
  const { pathname } = useLocation()

  if (pathname === '/cart' || pathname.startsWith('/product/')) return null

  const host = document.getElementById('app-shell') || document.body

  return createPortal(
    <Link
      to="/cart"
      aria-label={`السلة (${count} صنف)`}
      className="fixed z-40 flex items-center gap-2 rounded-full bg-secondary px-4 py-3 text-white shadow-[0_12px_30px_-8px_rgba(23,74,58,0.7)] active:scale-95 transition-transform left-[calc(1rem+env(safe-area-inset-left,0px))] bottom-[calc(4.75rem+env(safe-area-inset-bottom,0px))] md:left-6 md:bottom-6"
    >
      <span className="relative flex items-center justify-center">
        <ShoppingCart size={22} />
        {count > 0 && (
          <span
            key={count}
            className="pop absolute -top-2 -left-2 min-w-[20px] h-5 px-1 rounded-full bg-red-600 text-white text-[11px] font-bold flex items-center justify-center ring-2 ring-white"
          >
            {count}
          </span>
        )}
      </span>
      <span className="text-[13px] font-bold hidden sm:inline">{count > 0 ? 'السلة' : 'السلة'}</span>
    </Link>,
    host,
  )
}
