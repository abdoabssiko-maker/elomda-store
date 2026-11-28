import { Link } from 'react-router-dom'
import { Heart } from 'lucide-react'
import Header from '../components/Header'
import ProductCard from '../components/ProductCard'
import { useCart } from '../hooks/useCart'
import { useProducts } from '../hooks/useProducts'

export default function Favorites({ search, onSearchChange }) {
  const { favorites } = useCart()
  const { products, loading } = useProducts()
  const list = products.filter((p) => favorites.includes(p.sku))

  return (
    <>
      <Header search={search} onSearchChange={onSearchChange} />
      <div className="mx-auto w-full max-w-6xl px-3 md:px-8 pt-3 md:pt-6 pb-28 md:pb-12">
        <h1 className="font-display text-xl md:text-2xl font-black text-stone-900">المفضلة</h1>
        <p className="text-[12px] md:text-sm text-stone-500 mt-0.5">الأصناف اللي بتطلبها على طول — إعادة الطلب بقت أسهل</p>

        {loading ? (
          <div className="mt-4 grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
            {Array.from({ length: 4 }).map((_, i) => (
              <div key={i} className="h-56 animate-pulse rounded-2xl bg-stone-100" />
            ))}
          </div>
        ) : list.length === 0 ? (
          <div className="mt-4 rounded-3xl border border-dashed border-stone-300 py-16 text-center">
            <Heart size={34} className="mx-auto text-stone-300" />
            <p className="mt-3 text-sm font-bold text-stone-700">قائمة المفضلة فاضية</p>
            <p className="text-[12px] text-stone-500 mt-1">دوس على القلب في أي منتج وهتلاقيه هنا</p>
            <Link to="/categories" className="mt-4 inline-block rounded-full bg-primary px-5 py-2.5 text-[13px] font-bold text-white active:scale-95 transition">
              ابدأ التسوّق
            </Link>
          </div>
        ) : (
          <div className="mt-4 grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2.5 md:gap-4">
            {list.map((p, i) => (
              <ProductCard key={p.id || p.sku} product={p} index={i} />
            ))}
          </div>
        )}
      </div>
    </>
  )
}
