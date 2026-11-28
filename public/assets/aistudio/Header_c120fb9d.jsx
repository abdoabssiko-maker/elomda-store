import { useNavigate } from 'react-router-dom'
import { Search, Bookmark } from 'lucide-react'

export const LOGO_URL =
  'https://api.whacka.app/storage/v1/object/public/app-images/platform/chat/image/a30c2758-eaaf-4e8b-9535-618ca8659022/fa6e9e93-efa8-470a-9ff8-1a54dabb9b9c.png'

export default function Header({ search, onSearchChange }) {
  const navigate = useNavigate()

  const submit = (e) => {
    e.preventDefault()
    const q = (search || '').trim()
    if (q) navigate(`/search?q=${encodeURIComponent(q)}`)
  }

  return (
    <header className="sticky top-0 z-20 shrink-0 bg-white/95 backdrop-blur border-b border-stone-200/70 pt-[env(safe-area-inset-top,0px)]">
      <div className="mx-auto w-full max-w-6xl px-3 md:px-8 py-2.5 flex items-center gap-2 md:gap-4">
        {/* شعار المتجر - يسار */}
        <a href="#/" className="flex items-center gap-2 shrink-0 group">
          <img
            src={LOGO_URL}
            alt="عبدالسلام العمدة"
            className="h-10 w-10 md:h-12 md:w-12 object-contain drop-shadow-sm transition-transform group-active:scale-95"
          />
          <div className="leading-tight hidden sm:block">
            <div className="font-display font-black text-[15px] md:text-lg text-secondary">عبدالسلام العمدة</div>
            <div className="text-[10px] md:text-[11px] text-stone-500">تجارة المواد الغذائية</div>
          </div>
        </a>

        <form onSubmit={submit} className="flex-1 min-w-0">
          <label className="flex items-center gap-2 h-11 md:h-12 rounded-full bg-stone-100/90 border border-stone-200/80 px-3.5 focus-within:bg-white focus-within:border-primary/50 focus-within:ring-4 focus-within:ring-primary/10 transition">
            <Search size={18} className="text-stone-400 shrink-0" />
            <input
              value={search || ''}
              onChange={(e) => onSearchChange?.(e.target.value)}
              onFocus={() => {
                if (onSearchChange && location.pathname !== '/search' && !search) navigate('/search')
              }}
              inputMode="search"
              placeholder="بتدور على منتج معين؟"
              className="flex-1 min-w-0 bg-transparent outline-none text-[13px] md:text-sm placeholder:text-stone-400 text-stone-800"
            />
          </label>
        </form>

        <a
          href="#/favorites"
          aria-label="المفضلة"
          className="hidden md:flex h-11 w-11 shrink-0 items-center justify-center rounded-full bg-stone-100 text-secondary hover:bg-stone-200 transition"
        >
          <Bookmark size={19} />
        </a>
      </div>
    </header>
  )
}
