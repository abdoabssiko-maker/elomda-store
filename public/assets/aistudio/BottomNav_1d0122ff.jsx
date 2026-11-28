import { Link, useLocation } from 'react-router-dom'
import { Home, LayoutGrid, BadgePercent, Bookmark, Menu } from 'lucide-react'

const TABS = [
  { to: '/', label: 'الرئيسية', icon: Home },
  { to: '/categories', label: 'الأقسام', icon: LayoutGrid },
  { to: '/offers', label: 'العروض', icon: BadgePercent },
  { to: '/favorites', label: 'المفضلة', icon: Bookmark },
  { to: '/more', label: 'المزيد', icon: Menu },
]

function isActive(pathname, to) {
  if (to === '/') return pathname === '/'
  return pathname.startsWith(to)
}

export default function BottomNav() {
  const { pathname } = useLocation()
  return (
    <nav
      className="md:hidden fixed bottom-0 inset-x-0 z-30 bg-white/95 backdrop-blur border-t border-stone-200/80 pb-[env(safe-area-inset-bottom,0px)] pl-[env(safe-area-inset-left,0px)] pr-[env(safe-area-inset-right,0px)]"
      aria-label="التنقل"
    >
      <ul className="flex items-stretch justify-between px-1">
        {TABS.map((t) => {
          const active = isActive(pathname, t.to)
          const Icon = t.icon
          return (
            <li key={t.to} className="flex-1">
              <Link
                to={t.to}
                className="flex flex-col items-center justify-center gap-0.5 py-2 min-h-[56px] active:scale-95 transition-transform"
              >
                <span
                  className={`flex h-8 w-12 items-center justify-center rounded-full transition-colors ${
                    active ? 'bg-primary/10 text-primary' : 'text-stone-400'
                  }`}
                >
                  <Icon size={20} strokeWidth={active ? 2.4 : 2} />
                </span>
                <span className={`text-[10px] ${active ? 'text-primary font-bold' : 'text-stone-500'}`}>{t.label}</span>
              </Link>
            </li>
          )
        })}
      </ul>
    </nav>
  )
}
