import {
  Droplets,
  CupSoda,
  Wheat,
  Utensils,
  Soup,
  Droplet,
  CookingPot,
  Coffee,
  Popcorn,
  Cookie,
  SprayCan,
  Milk,
  ShoppingBag,
} from 'lucide-react'

/* أيقونة كل قسم — رسم موحّد بدل الإيموجي */
const MAP = {
  oils: Droplets,
  drinks: CupSoda,
  staples: Wheat,
  pasta: Utensils,
  noodles: Soup,
  sauces: Droplet,
  broth: CookingPot,
  hot: Coffee,
  chips: Popcorn,
  snacks: Cookie,
  cleaning: SprayCan,
  dairy: Milk,
}

export default function CategoryIcon({ slug, size = 22, className = '', strokeWidth = 2 }) {
  const Cmp = MAP[slug] || ShoppingBag
  return <Cmp size={size} strokeWidth={strokeWidth} className={className} aria-hidden="true" />
}
