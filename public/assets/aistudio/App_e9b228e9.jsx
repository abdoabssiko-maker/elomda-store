import { useEffect, useRef, useState } from 'react'
import { HashRouter, Routes, Route, NavLink, useLocation } from 'react-router-dom'
import { Home, LayoutGrid, BadgePercent, Bookmark, Menu, ShoppingCart, Check, AlertCircle } from 'lucide-react'
import { CartProvider, useCart } from './hooks/useCart'
import BottomNav from './components/BottomNav'
import FloatingCart from './components/FloatingCart'
import HomePage from './pages/Home'
import Categories from './pages/Categories'
import CategoryPage from './pages/CategoryPage'
import Product from './pages/Product'
import Offers from './pages/Offers'
import Favorites from './pages/Favorites'
import More from './pages/More'
import Cart from './pages/Cart'
import Orders from './pages/Orders'
import Search from './pages/Search'
import Admin from './pages/Admin'
import { money, FREE_DELIVERY_OVER } from './shop'
const NAV = [
  { to: '/', label: 'الرئيسية', icon: Home },
  { to: '/categories', label: 'الأقسام', icon: LayoutGrid },
  { to: '/offers', label: 'العروض', icon: BadgePercent },
  { to: '/favorites', label: 'المفضلة', icon: Bookmark },
  { to: '/more', label: 'المزيد', icon: Menu },
]

function ScrollReset({ scrollRef }) {
  const { pathname } = useLocation()
  useEffect(() => {
    if (scrollRef.current) scrollRef.current.scrollTop = 0
  }, [pathname, scrollRef])
  return null
}

function Sidebar() {
  const { count } = useCart()
  return (
    <aside className="hidden md:flex md:w-60 shrink-0 flex-col border-l border-stone-200/70 bg-[#FCFAF7] px-3 py-5 gap-1">
      <div className="px-3 pb-3 text-[10.5px] font-bold tracking-wide text-stone-400">تصفّح المتجر</div>
      {NAV.map((n) => (
        <NavLink
          key={n.to}
          to={n.to}
          end={n.to === '/'}
          className={({ isActive }) =>
            `flex items-center gap-2.5 rounded-xl px-3 py-2.5 text-[13px] font-bold transition ${
              isActive ? 'bg-primary/10 text-primary' : 'text-stone-600 hover:bg-stone-200/50'
            }`
          }
        >
          <n.icon size={18} />
          {n.label}
        </NavLink>
      ))}
      <div className="mt-2 h-px bg-stone-200/70" />
      <NavLink
        to="/cart"
        className={({ isActive }) =>
          `flex items-center gap-2.5 rounded-xl px-3 py-2.5 text-[13px] font-bold transition ${
            isActive ? 'bg-secondary/10 text-secondary' : 'text-stone-600 hover:bg-stone-200/50'
          }`
        }
      >
        <ShoppingCart size={18} />
        السلة
        {count > 0 && (
          <span className="ms-auto min-w-[20px] h-5 px-1 rounded-full bg-red-600 text-white text-[11px] font-bold flex items-center justify-center">
            {count}
          </span>
        )}
      </NavLink>
      <div className="mt-auto rounded-xl bg-white border border-stone-200/80 p-3 text-[11px] leading-relaxed text-stone-500">
        <span className="font-bold text-stone-700">دفع عند الاستلام</span>
        <br />
        توصيل مجاني فوق {money(FREE_DELIVERY_OVER)}
      </div>
    </aside>
  )
}

function Toast() {
  const { flash } = useCart()
  if (!flash) return null
  return (
    <div className="pointer-events-none fixed inset-x-0 z-50 flex justify-center px-4 bottom-[calc(9.5rem+env(safe-area-inset-bottom,0px))] md:bottom-24">
      <div className="pop flex items-center gap-2 rounded-full bg-stone-900/90 px-4 py-2.5 text-center text-[12.5px] font-bold text-white shadow-xl">
        {flash.warn ? <AlertCircle size={15} className="shrink-0 text-amber-400" /> : <Check size={15} className="shrink-0 text-emerald-400" />}
        {flash.text || `أضفت ${flash.name} (${flash.unit})`}
      </div>
    </div>
  )
}

function Shell() {
  const [search, setSearch] = useState('')
  const scrollRef = useRef(null)
  const { pathname } = useLocation()

  useEffect(() => {
    if (pathname !== '/search') setSearch('')
  }, [pathname])

  const pageProps = { search, onSearchChange: setSearch }

  return (
    <div className="h-full flex flex-col bg-white">
      <div className="flex-1 min-h-0 flex">
        <Sidebar />
        <main ref={scrollRef} className="flex-1 min-w-0 overflow-y-auto">
          <ScrollReset scrollRef={scrollRef} />
          <Routes>
            <Route path="/" element={<HomePage {...pageProps} />} />
            <Route path="/categories" element={<Categories {...pageProps} />} />
            <Route path="/category/:slug" element={<CategoryPage {...pageProps} />} />
            <Route path="/product/:sku" element={<Product {...pageProps} />} />
            <Route path="/offers" element={<Offers {...pageProps} />} />
            <Route path="/favorites" element={<Favorites {...pageProps} />} />
            <Route path="/search" element={<Search {...pageProps} />} />
            <Route path="/cart" element={<Cart {...pageProps} />} />
            <Route path="/orders" element={<Orders {...pageProps} />} />
            <Route path="/admin" element={<Admin {...pageProps} />} />
            <Route path="/more" element={<More {...pageProps} />} />
            <Route path="*" element={<HomePage {...pageProps} />} />
          </Routes>
        </main>
      </div>
      <BottomNav />
      <FloatingCart />
      <Toast />
    </div>
  )
}

export default function App() {
  useEffect(() => {
    document.documentElement.lang = 'ar'
    document.documentElement.dir = 'rtl'
  }, [])

  return (
    <CartProvider>
      <HashRouter>
        <Shell />
      </HashRouter>
    </CartProvider>
  )
}
