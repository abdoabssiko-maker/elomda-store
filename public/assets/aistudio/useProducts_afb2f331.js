import { useLiveShared } from '../lib/useLive'

export function useProducts() {
  const { data, loading, error } = useLiveShared('products', { order: 'name' })
  return { products: Array.isArray(data) ? data : [], loading, error }
}

export function useOffers() {
  const { data, loading } = useLiveShared('products', { filters: { offer: true } })
  return { offers: Array.isArray(data) ? data : [], loading }
}
